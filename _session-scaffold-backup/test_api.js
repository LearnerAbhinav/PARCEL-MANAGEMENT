const http = require('http');

const loginData = JSON.stringify({
    userId: 'customer1',
    password: 'Password@123'
});

const req = http.request({
    hostname: 'localhost',
    port: 8088,
    path: '/api/auth/login',
    method: 'POST',
    headers: {
        'Content-Type': 'application/json',
        'Content-Length': loginData.length
    }
}, (res) => {
    let data = '';
    res.on('data', chunk => data += chunk);
    res.on('end', () => {
        console.log('Login Status:', res.statusCode);
        const parsed = JSON.parse(data);
        console.log('Token:', parsed.token ? 'Received' : 'Not received');
        
        if (parsed.token) {
            // Test /api/customers/me
            const meReq = http.request({
                hostname: 'localhost',
                port: 8088,
                path: '/api/customers/me',
                method: 'GET',
                headers: {
                    'Authorization': 'Bearer ' + parsed.token
                }
            }, (meRes) => {
                let meData = '';
                meRes.on('data', chunk => meData += chunk);
                meRes.on('end', () => {
                    console.log('Customers /me Status:', meRes.statusCode);
                    console.log('Customers /me Data:', meData);
                });
            });
            meReq.on('error', e => console.error('/me Error:', e));
            meReq.end();
        }
    });
});

req.on('error', e => console.error('Login Error:', e));
req.write(loginData);
req.end();
