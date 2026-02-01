import mysql.connector
from mysql.connector import Error

def add_status_column():
    try:
        connection = mysql.connector.connect(
            host='127.0.0.1',
            database='rental_db',
            user='root',
            password='15811079534yz.'
        )
        if connection.is_connected():
            cursor = connection.cursor()

            # 添加 status 字段
            sql = """
            ALTER TABLE users
            ADD COLUMN status VARCHAR(20) DEFAULT 'ACTIVE'
            COMMENT '用户状态：ACTIVE-正常, SUSPENDED-暂停, BANNED-封禁'
            AFTER phone
            """
            cursor.execute(sql)
            print("✓ Added status column to users table")

            # 更新现有数据
            cursor.execute("UPDATE users SET status = 'ACTIVE' WHERE status IS NULL")
            print("✓ Updated existing records")

            connection.commit()
            cursor.close()
            connection.close()
            print("✓ Database migration completed successfully")

    except Error as e:
        print(f"Error: {e}")

if __name__ == "__main__":
    add_status_column()
