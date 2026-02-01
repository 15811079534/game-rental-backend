import pymysql

try:
    connection = pymysql.connect(
        host='localhost',
        port=3306,
        user='root',
        password='',
        database='game_rental'
    )
    print("✅ 数据库连接成功！")

    with connection.cursor() as cursor:
        cursor.execute("SELECT VERSION()")
        version = cursor.fetchone()
        print(f"MySQL版本: {version[0]}")

        cursor.execute("SHOW TABLES")
        tables = cursor.fetchall()
        print(f"\n数据库中的表 ({len(tables)}个):")
        for table in tables:
            print(f"  - {table[0]}")

    connection.close()

except pymysql.err.OperationalError as e:
    print(f"❌ 数据库连接失败: {e}")
    print("\n可能的原因:")
    print("1. MySQL服务未启动")
    print("2. 数据库'game_rental'不存在")
    print("3. 用户名或密码错误")
    print("4. 端口号错误")
except Exception as e:
    print(f"❌ 发生错误: {e}")
