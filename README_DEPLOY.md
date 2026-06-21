 # 部署与运行说明（smart-medicine）





这个文件是作者用ai生成的，初学者对部分内容可以不看，主要是看作者在controller，mapper，
等结构上的注释，希望对你们有帮助

还有就是记得将qq以及数据库密码改成你自己的，

作者也希望你能通过学习AI的知识为本系统增添一个“智能医生的功能”







 本文档说明如何在本地、Docker 和 CI 环境中部署本项目，及必要的安全注意事项。

 ## 前提
 - JDK 17+
 - Maven
 - MySQL（或其他兼容的 JDBC 数据库）
 - 可选：Docker / docker-compose

 ## 重要安全原则
 - 不要将真实凭据写入源码。项目已改为通过环境变量读取敏感配置。
 - 推送到远程前确认 `.gitignore` 已包含 `.idea/`, `.vscode/`, `target/`, `uploads/`, `.env` 等。
 - 若凭据曾提交到 Git 历史，请先重置密码/密钥，然后清理历史（BFG/git filter-repo），并与合作者协调。

 ## 必要环境变量
 在运行前请设置以下环境变量：

 - SPRING_DATASOURCE_URL（可选，默认见 example）
 - SPRING_DATASOURCE_USERNAME（可选）
 - SPRING_DATASOURCE_PASSWORD（必填）
 - SPRING_MAIL_USERNAME（如果启用邮件）
 - SPRING_MAIL_PASSWORD（如果启用邮件）

 示例（Linux/macOS）：
 ```bash
 export SPRING_DATASOURCE_PASSWORD='your_db_password'
 export SPRING_DATASOURCE_USERNAME='appuser'
 export SPRING_MAIL_USERNAME='you@qq.com'
 export SPRING_MAIL_PASSWORD='your_mail_password'
 ```

 示例（Windows PowerShell）：
 ```powershell
 $env:SPRING_DATASOURCE_PASSWORD="your_db_password"
 $env:SPRING_DATASOURCE_USERNAME="appuser"
 $env:SPRING_MAIL_USERNAME="you@qq.com"
 $env:SPRING_MAIL_PASSWORD="your_mail_password"
 ```

 ## 数据库准备
 1. 创建数据库并授权（示例）：
 ```sql
 CREATE DATABASE smart_medicine CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
 CREATE USER 'appuser'@'localhost' IDENTIFIED BY 'strong_password';
 GRANT ALL PRIVILEGES ON smart_medicine.* TO 'appuser'@'localhost';
 FLUSH PRIVILEGES;
 ```
 2. 将 `SPRING_DATASOURCE_USERNAME`/`SPRING_DATASOURCE_PASSWORD` 指向上面创建的账号。

 ## 本地构建与运行
 1. 构建：
 ```bash
 mvn clean package
 ```
 2. 运行：
 ```bash
 java -jar target/smart-medicine-0.0.1-SNAPSHOT.jar
 ```
 或使用 Maven 运行：
 ```bash
 mvn spring-boot:run
 ```

 应用默认监听端口 8080（可通过 Spring 配置覆盖）。

 ## Docker（可选）
 示例 Dockerfile（项目根）：
 ```dockerfile
 FROM eclipse-temurin:17-jre
 ARG JAR_FILE=target/*.jar
 COPY ${JAR_FILE} app.jar
 ENV SPRING_DATASOURCE_PASSWORD=""
 ENV SPRING_MAIL_PASSWORD=""
 EXPOSE 8080
 ENTRYPOINT ["java","-jar","/app.jar"]
 ```

 构建镜像并运行：
 ```bash
 mvn clean package -DskipTests
 docker build -t smart-medicine:latest .
 docker run -d -p 8080:8080 \
   -e SPRING_DATASOURCE_URL="jdbc:mysql://db:3306/smart_medicine" \
   -e SPRING_DATASOURCE_USERNAME="appuser" \
   -e SPRING_DATASOURCE_PASSWORD="strong_password" \
   -e SPRING_MAIL_USERNAME="you@qq.com" \
   -e SPRING_MAIL_PASSWORD="your_mail_password" \
   --name smart-medicine smart-medicine:latest
 ```

 示例 docker-compose.yml（简略）：
 ```yaml
 version: '3.8'
 services:
   db:
     image: mysql:8.0
     environment:
       MYSQL_DATABASE: smart_medicine
       MYSQL_USER: appuser
       MYSQL_PASSWORD: strong_password
       MYSQL_ROOT_PASSWORD: root_password
     volumes:
       - db-data:/var/lib/mysql

   app:
     image: smart-medicine:latest
     ports:
       - '8080:8080'
     environment:
       SPRING_DATASOURCE_URL: jdbc:mysql://db:3306/smart_medicine
       SPRING_DATASOURCE_USERNAME: appuser
       SPRING_DATASOURCE_PASSWORD: strong_password
     depends_on:
       - db

 volumes:
   db-data:
 ```

 ## CI/CD 建议
 - 在 GitHub Actions/GitLab CI 等平台使用 Secrets 管理凭据（不要把凭据写到 workflow 文件）。
 - 构建时使用 `mvn -DskipTests package`，并将产物推到私有镜像仓库或部署服务器。

 ## 发布前检查清单（必做）
 1. `.gitignore` 覆盖：`.idea/`, `.vscode/`, `target/`, `uploads/`, `.env`。
 2. `src/main/resources/application.properties` 不含明文凭据（使用环境变量）。
 3. 确认 `uploads/` 不在仓库中，如果包含敏感用户文件，请移出并使用对象存储或独立挂载目录。
 4. 若曾提交过凭据：先更换凭据，再使用 BFG/git filter-repo 清理历史并强制推送（谨慎）。

 ## 常见问题
 - 数据库连接失败：检查 `SPRING_DATASOURCE_URL`、用户名、密码及数据库是否可访问。  
 - 邮件发送失败：检查 SMTP 配置与账号授权（QQ 邮箱可能需要开启 SMTP/授权码）。

 ---
 如需，我可以：生成 `docker-compose.yml`、为 CI 生成示例 workflow，或自动生成一键清理/移除敏感文件的脚本。请选择下一步。
