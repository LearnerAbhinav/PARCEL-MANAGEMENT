import urllib.request, json

try:
    import pymysql
    connection = pymysql.connect(host='localhost', user='root', password='password', database='auth_db')
    with connection.cursor() as cursor:
        cursor.execute("""
            INSERT IGNORE INTO users (user_id, password_hash, role, active) 
            VALUES ('customer1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'CUSTOMER', 1),
                   ('officer1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'OFFICER', 1);
        """)
    connection.commit()
    print('Inserted via pymysql')
except ImportError:
    try:
        import mysql.connector
        connection = mysql.connector.connect(host='localhost', user='root', password='password', database='auth_db')
        cursor = connection.cursor()
        cursor.execute("""
            INSERT IGNORE INTO users (user_id, password_hash, role, active) 
            VALUES ('customer1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'CUSTOMER', 1),
                   ('officer1', '$2b$12$K6GkxEzSYFT8S5lhNLqavOBnGJ3vDmPnmzrRr43k1U/G7IpkFDw8K', 'OFFICER', 1);
        """)
        connection.commit()
        print('Inserted via mysql.connector')
    except ImportError:
        print('No MySQL driver found in Python. Please install mysql-connector-python or pymysql.')
