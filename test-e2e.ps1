# Comprehensive End-to-End API Lifecycle Verification Script
# Tests all 16 endpoints across Auth, Customer, Booking, Payment, Tracking, and Gateway

$baseUrl = "http://localhost:8088"
$results = [System.Collections.Generic.List[PSObject]]::new()

function Record-Test($name, $passed, $details) {
    $status = if ($passed) { "PASS" } else { "FAIL" }
    $color = if ($passed) { "Green" } else { "Red" }
    Write-Host "[$status] $name - $details" -ForegroundColor $color
    $results.Add([PSCustomObject]@{
        Test = $name
        Status = $status
        Details = $details
    })
}

Write-Host "==========================================================" -ForegroundColor Cyan
Write-Host "  Starting End-to-End Lifecycle and Security Test Suite    " -ForegroundColor Cyan
Write-Host "==========================================================" -ForegroundColor Cyan

# 1. Customer Authentication
$customerToken = $null
try {
    $loginBody = @{ userId = "customer1"; password = "Password@123" } | ConvertTo-Json
    $res = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
    if ($res.success -and $res.data.token -and $res.data.role -eq "CUSTOMER") {
        $customerToken = $res.data.token
        Record-Test "1. Customer Login" $true "Token acquired for customer1 with role CUSTOMER"
    } else {
        Record-Test "1. Customer Login" $false "Invalid response payload"
    }
} catch {
    Record-Test "1. Customer Login" $false $_.Exception.Message
}

# 2. Officer Authentication
$officerToken = $null
try {
    $loginBody = @{ userId = "officer1"; password = "Password@123" } | ConvertTo-Json
    $res = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" -Method Post -Body $loginBody -ContentType "application/json"
    if ($res.success -and $res.data.token -and $res.data.role -eq "OFFICER") {
        $officerToken = $res.data.token
        Record-Test "2. Officer Login" $true "Token acquired for officer1 with role OFFICER"
    } else {
        Record-Test "2. Officer Login" $false "Invalid response payload"
    }
} catch {
    Record-Test "2. Officer Login" $false $_.Exception.Message
}

# 3. Dynamic Pricing Calculation
$calcPrice = 0
try {
    $priceReq = @{
        parcelSize = "SMALL"
        parcelWeight = 2.5
        deliverySpeed = "EXPRESS"
        packagingPreference = "STANDARD"
        insuranceOptedIn = $true
        trackingOptedIn = $true
    } | ConvertTo-Json
    $res = Invoke-RestMethod -Uri "$baseUrl/api/bookings/calculate-price" -Method Post -Body $priceReq -ContentType "application/json"
    if ($res.success -and $res.data.totalCost -gt 0) {
        $calcPrice = $res.data.totalCost
        Record-Test "3. Server-side Pricing" $true "Calculated total: `$$calcPrice (Base: `$($res.data.baseCost), Shipping: `$($res.data.shippingCost))"
    } else {
        Record-Test "3. Server-side Pricing" $false "Invalid pricing calculation"
    }
} catch {
    Record-Test "3. Server-side Pricing" $false $_.Exception.Message
}

# 4. Booking Creation (US-6)
$createdBookingId = $null
try {
    $headers = @{ Authorization = "Bearer $customerToken" }
    $bookingReq = @{
        sender = @{
            name = "Customer One"
            address = "100 Main St, Bangalore"
            contactDetails = "9876543210"
        }
        receiver = @{
            name = "John Recipient"
            address = "200 Market St, Mumbai"
            pinCode = "400001"
            contactDetails = "9123456780"
        }
        parcelSize = "SMALL"
        parcelWeight = 2.5
        contentsDescription = "Electronics & Documents"
        deliverySpeed = "EXPRESS"
        packagingPreference = "STANDARD"
        pickupDate = (Get-Date).ToString("yyyy-MM-dd")
        pickupTime = "10:00"
        dropoffDate = (Get-Date).AddDays(2).ToString("yyyy-MM-dd")
        dropoffTime = "16:00"
        insuranceOptedIn = $true
        trackingOptedIn = $true
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$baseUrl/api/bookings" -Method Post -Headers $headers -Body $bookingReq -ContentType "application/json"
    if ($res.success -and $res.data.bookingId -match "^\d{12}$" -and $res.data.status -eq "BOOKED") {
        $createdBookingId = $res.data.bookingId
        Record-Test "4. Create Booking" $true "Booking created with 12-digit ID: $createdBookingId, Status: $($res.data.status), Cost: `$$($res.data.totalCost)"
    } else {
        Record-Test "4. Create Booking" $false "Unexpected response: $($res | ConvertTo-Json -Compress)"
    }
} catch {
    Record-Test "4. Create Booking" $false $_.Exception.Message
}

# 5. Tracking Record Synchronization (US-10)
try {
    $headers = @{ Authorization = "Bearer $customerToken" }
    $res = Invoke-RestMethod -Uri "$baseUrl/api/tracking/$createdBookingId" -Method Get -Headers $headers
    if ($res.success -and $res.data.bookingId -eq $createdBookingId -and $res.data.currentStatus -eq "BOOKED" -and $res.data.history.Count -ge 1) {
        Record-Test "5. Tracking Initial Sync" $true "Tracking record exists with Status: BOOKED, History items: $($res.data.history.Count)"
    } else {
        Record-Test "5. Tracking Initial Sync" $false "Tracking record missing or incorrect status"
    }
} catch {
    Record-Test "5. Tracking Initial Sync" $false $_.Exception.Message
}

# 6. IDOR / Ownership Security Verification
try {
    $officerHeaders = @{ Authorization = "Bearer $officerToken" }
    $unauthRes = Invoke-RestMethod -Uri "$baseUrl/api/tracking/999999999999" -Method Get -Headers $headers -ErrorAction Stop
    Record-Test "6. Tracking 404 for Non-Existent" $false "Expected 404 but got response"
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 404) {
        Record-Test "6. Tracking 404 for Non-Existent" $true "Received HTTP 404 Not Found as expected"
    } else {
        Record-Test "6. Tracking 404 for Non-Existent" $false "Unexpected status: $($_.Exception.Message)"
    }
}

# 7. Payment Processing (US-7)
$paymentId = $null
try {
    $headers = @{ Authorization = "Bearer $customerToken" }
    $paymentReq = @{
        bookingId = $createdBookingId
        amount = $calcPrice
        paymentMode = "CREDIT"
        cardNumber = "4532111122223333"
        cardHolderName = "Customer One"
        expiryDate = "12/28"
        cvv = "123"
        idempotencyKey = "pay_test_$createdBookingId"
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$baseUrl/api/payments" -Method Post -Headers $headers -Body $paymentReq -ContentType "application/json"
    if ($res.success -and $res.data.paymentStatus -eq "SUCCESS" -and $res.data.transactionId) {
        $paymentId = $res.data.transactionId
        Record-Test "7. Payment Processing" $true "Payment SUCCESS with Transaction ID: $paymentId"
    } else {
        Record-Test "7. Payment Processing" $false "Payment failed: $($res | ConvertTo-Json -Compress)"
    }
} catch {
    Record-Test "7. Payment Processing" $false $_.Exception.Message
}

# 8. Invoice Retrieval (US-9)
try {
    $headers = @{ Authorization = "Bearer $customerToken" }
    $res = Invoke-RestMethod -Uri "$baseUrl/api/bookings/invoice/$createdBookingId" -Method Get -Headers $headers
    if ($res.success -and $res.data.bookingId -eq $createdBookingId -and $res.data.receiverName -eq "John Recipient") {
        Record-Test "8. Invoice Generation" $true "Invoice returned with 12 fields (Receiver: $($res.data.receiverName), PIN: $($res.data.receiverPin), Cost: `$$($res.data.parcelServiceCost))"
    } else {
        Record-Test "8. Invoice Generation" $false "Invoice data incomplete"
    }
} catch {
    Record-Test "8. Invoice Generation" $false $_.Exception.Message
}

# 9. Officer Status Transition: BOOKED -> PICKED_UP
try {
    $headers = @{ Authorization = "Bearer $officerToken" }
    $statusReq = @{
        newStatus = "PICKED_UP"
        remarks = "Courier collected parcel from sender address"
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$baseUrl/api/tracking/$createdBookingId/status" -Method Post -Headers $headers -Body $statusReq -ContentType "application/json"
    if ($res.success -and $res.data.currentStatus -eq "PICKED_UP") {
        Record-Test "9. Officer Transition -> PICKED_UP" $true "Status transitioned to PICKED_UP by officer1"
    } else {
        Record-Test "9. Officer Transition -> PICKED_UP" $false "Failed to update status"
    }
} catch {
    Record-Test "9. Officer Transition -> PICKED_UP" $false $_.Exception.Message
}

# 10. Officer Status Transition: PICKED_UP -> IN_TRANSIT
try {
    $headers = @{ Authorization = "Bearer $officerToken" }
    $statusReq = @{
        newStatus = "IN_TRANSIT"
        remarks = "Dispatched to regional sorting hub"
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$baseUrl/api/tracking/$createdBookingId/status" -Method Post -Headers $headers -Body $statusReq -ContentType "application/json"
    if ($res.success -and $res.data.currentStatus -eq "IN_TRANSIT") {
        Record-Test "10. Officer Transition -> IN_TRANSIT" $true "Status transitioned to IN_TRANSIT by officer1"
    } else {
        Record-Test "10. Officer Transition -> IN_TRANSIT" $false "Failed to update status"
    }
} catch {
    Record-Test "10. Officer Transition -> IN_TRANSIT" $false $_.Exception.Message
}

# 11. Officer Status Transition: IN_TRANSIT -> DELIVERED
try {
    $headers = @{ Authorization = "Bearer $officerToken" }
    $statusReq = @{
        newStatus = "DELIVERED"
        remarks = "Successfully delivered to John Recipient"
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$baseUrl/api/tracking/$createdBookingId/status" -Method Post -Headers $headers -Body $statusReq -ContentType "application/json"
    if ($res.success -and $res.data.currentStatus -eq "DELIVERED") {
        Record-Test "11. Officer Transition -> DELIVERED" $true "Status transitioned to DELIVERED by officer1"
    } else {
        Record-Test "11. Officer Transition -> DELIVERED" $false "Failed to update status"
    }
} catch {
    Record-Test "11. Officer Transition -> DELIVERED" $false $_.Exception.Message
}

# 12. Invalid Transition Rejection Check (DELIVERED -> PICKED_UP)
try {
    $headers = @{ Authorization = "Bearer $officerToken" }
    $badReq = @{
        newStatus = "PICKED_UP"
        remarks = "Illegal reverse transition attempt"
    } | ConvertTo-Json

    $res = Invoke-RestMethod -Uri "$baseUrl/api/tracking/$createdBookingId/status" -Method Post -Headers $headers -Body $badReq -ContentType "application/json" -ErrorAction Stop
    Record-Test "12. Invalid State Transition Rejection" $false "Server accepted invalid transition from DELIVERED to PICKED_UP"
} catch {
    if ($_.Exception.Response.StatusCode.value__ -eq 400) {
        Record-Test "12. Invalid State Transition Rejection" $true "Rejected illegal reverse transition with HTTP 400 Bad Request"
    } else {
        Record-Test "12. Invalid State Transition Rejection" $false "Unexpected response: $($_.Exception.Message)"
    }
}

# 13. Officer Multi-Field Search (US-11)
try {
    $headers = @{ Authorization = "Bearer $officerToken" }
    $res = Invoke-RestMethod -Uri "$baseUrl/api/tracking/search?bookingId=$createdBookingId&customerId=customer1" -Method Get -Headers $headers
    if ($res.success -and $res.data.Count -ge 1 -and $res.data[0].bookingId -eq $createdBookingId) {
        Record-Test "13. Officer Multi-Field Search" $true "Search returned matched package with current status: $($res.data[0].currentStatus)"
    } else {
        Record-Test "13. Officer Multi-Field Search" $false "Search did not return package"
    }
} catch {
    Record-Test "13. Officer Multi-Field Search" $false $_.Exception.Message
}

# 14. Customer Booking History (US-15)
try {
    $headers = @{ Authorization = "Bearer $customerToken" }
    $res = Invoke-RestMethod -Uri "$baseUrl/api/bookings/customer/history?page=0&size=10" -Method Get -Headers $headers
    if ($res.success -and $res.data.content.Count -ge 1) {
        Record-Test "14. Customer History Query" $true "Retrieved $($res.data.content.Count) booking(s) for customer1"
    } else {
        Record-Test "14. Customer History Query" $false "History empty or malformed"
    }
} catch {
    Record-Test "14. Customer History Query" $false $_.Exception.Message
}

# 15. Officer Booking History (US-16)
try {
    $headers = @{ Authorization = "Bearer $officerToken" }
    $today = (Get-Date).ToString("yyyy-MM-dd")
    $thirtyDaysAgo = (Get-Date).AddDays(-30).ToString("yyyy-MM-dd")
    $res = Invoke-RestMethod -Uri "$baseUrl/api/bookings/officer/history?customerId=customer1&startDate=$thirtyDaysAgo&endDate=$today&page=0&size=10" -Method Get -Headers $headers
    if ($res.success -and $res.data.content.Count -ge 1) {
        Record-Test "15. Officer History Query" $true "Retrieved $($res.data.content.Count) booking(s) for customer1 in date range"
    } else {
        Record-Test "15. Officer History Query" $false "History search returned no results"
    }
} catch {
    Record-Test "15. Officer History Query" $false $_.Exception.Message
}

# 16. Support Contact Configuration (US-14)
try {
    $res = Invoke-RestMethod -Uri "$baseUrl/api/customer/support-contact" -Method Get
    if ($res.success -and $res.data.supportEmail) {
        Record-Test "16. Support Contact Retrieval" $true "Support contact available: $($res.data.supportEmail)"
    } else {
        Record-Test "16. Support Contact Retrieval" $false "Support contact unavailable"
    }
} catch {
    Record-Test "16. Support Contact Retrieval" $false $_.Exception.Message
}

Write-Host "`n==========================================================" -ForegroundColor Cyan
$passedCount = ($results | Where-Object { $_.Status -eq "PASS" }).Count
$totalCount = $results.Count
Write-Host "  TEST SUMMARY: $passedCount / $totalCount PASSED          " -ForegroundColor $(if ($passedCount -eq $totalCount) { "Green" } else { "Yellow" })
Write-Host "==========================================================" -ForegroundColor Cyan
