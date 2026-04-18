# StudentHub — Student Management System

A full-stack **Spring Boot 4.0.5** web application for managing student records, with **MySQL** (Dockerized), **AWS S3** for photo uploads, and **EC2** deployment support.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.5-green)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![Docker](https://img.shields.io/badge/Docker-Compose-blue)
![AWS](https://img.shields.io/badge/AWS-S3%20%7C%20EC2-yellow)

---

## Features

| Feature | Description |
|---------|-------------|
| **CRUD Operations** | Create, Read, Update, Delete student records |
| **Search & Filter** | Search by name/email, filter by department |
| **Pagination & Sorting** | Paginated lists with sortable columns |
| **Photo Upload** | Upload student photos to AWS S3 |
| **Validation** | Server-side form validation with error feedback |
| **Responsive UI** | Bootstrap 5 with custom styling |
| **Docker Compose** | One-command local setup with MySQL |
| **EC2 Ready** | Deployment scripts for AWS EC2 |

## Tech Stack

- **Backend**: Spring Boot 4.0.5, Spring Data JPA, Hibernate
- **Frontend**: Thymeleaf, Bootstrap 5, Bootstrap Icons
- **Database**: MySQL 8.0 (Docker)
- **Cloud**: AWS S3 (photos), AWS EC2 (deployment)
- **Build**: Maven, Docker

---

## Prerequisites

- **Java 17+** (for local development without Docker)
- **Docker** & **Docker Compose** (for running MySQL and the app)
- **AWS Account** with S3 bucket and IAM credentials

---

## Quick Start (Local Development)

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd aws-ec2-s3
```

### 2. Start MySQL with Docker

```bash
docker compose up mysql -d
```

This starts a MySQL 8.0 container with:
- **Database**: `student_db`
- **User**: `student_user` / `student_pass`
- **Port**: `3306`

### 3. Configure AWS Credentials

```bash
cp .env.example .env
```

Edit `.env` with your AWS credentials:

```env
AWS_ACCESS_KEY_ID=your-access-key
AWS_SECRET_ACCESS_KEY=your-secret-key
AWS_REGION=us-east-1
S3_BUCKET_NAME=your-bucket-name
S3_ENABLED=true
```

### 4. Run the Application

**Option A — With Maven (development):**

```bash
# Set environment variables from .env, then:
./mvnw spring-boot:run
```

**Option B — With Docker Compose (production-like):**

```bash
docker compose up -d --build
```

### 5. Access the Application

Open: **http://localhost:8080**

---

## Application Structure

```
aws-ec2-s3/
├── src/main/java/com/learning/aws_ec2_s3/
│   ├── AwsEc2S3Application.java        # Main entry point
│   ├── controller/
│   │   └── StudentController.java       # MVC controller (all routes)
│   ├── model/
│   │   └── Student.java                 # JPA entity
│   ├── repository/
│   │   └── StudentRepository.java       # Data access layer
│   └── service/
│       ├── StudentService.java          # Business logic
│       └── S3StorageService.java        # AWS S3 operations
├── src/main/resources/
│   ├── application.properties           # App configuration
│   ├── templates/
│   │   ├── layout.html                  # Base layout
│   │   └── students/
│   │       ├── list.html                # Student list page
│   │       ├── form.html                # Create/Edit form
│   │       └── view.html                # Student detail page
│   └── static/css/
│       └── style.css                    # Custom styles
├── Dockerfile                           # Multi-stage Docker build
├── docker-compose.yml                   # MySQL + App containers
├── .env.example                         # Environment template
├── deploy/
│   ├── ec2-setup.sh                     # EC2 instance setup
│   └── deploy.sh                        # Deployment script
└── pom.xml                              # Maven configuration
```

---

## API Routes

| Method | URL | Description |
|--------|-----|-------------|
| `GET` | `/` | Redirect to student list |
| `GET` | `/students` | List students (with search, filter, pagination) |
| `GET` | `/students/new` | Show create form |
| `POST` | `/students` | Create a student |
| `GET` | `/students/{id}` | View student details |
| `GET` | `/students/{id}/edit` | Show edit form |
| `POST` | `/students/{id}` | Update a student |
| `POST` | `/students/{id}/delete` | Delete a student |

---

## Configuration Details

### application.properties

| Property | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:mysql://localhost:3306/student_db` | MySQL connection URL |
| `SPRING_DATASOURCE_USERNAME` | `student_user` | MySQL username |
| `SPRING_DATASOURCE_PASSWORD` | `student_pass` | MySQL password |
| `AWS_ACCESS_KEY_ID` | *(required)* | AWS IAM access key |
| `AWS_SECRET_ACCESS_KEY` | *(required)* | AWS IAM secret key |
| `AWS_REGION` | `us-east-1` | AWS region |
| `S3_BUCKET_NAME` | `student-mgmt-photos` | S3 bucket for photos |
| `S3_ENABLED` | `true` | Enable/disable S3 uploads |
| `SERVER_PORT` | `8080` | Application port |

All values can be overridden via environment variables.

---

## AWS S3 Setup

### 1. Create an S3 Bucket

1. Go to **AWS Console → S3 → Create Bucket**
2. Name: `your-bucket-name` (must be globally unique)
3. Region: Choose your preferred region
4. **Uncheck** "Block all public access" (for photo display)
5. Add this **Bucket Policy** for public read access:

```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "PublicReadGetObject",
            "Effect": "Allow",
            "Principal": "*",
            "Action": "s3:GetObject",
            "Resource": "arn:aws:s3:::your-bucket-name/*"
        }
    ]
}
```

### 2. Create IAM Credentials

1. Go to **AWS Console → IAM → Users → Create User**
2. Attach policy: `AmazonS3FullAccess` (or a custom policy for specific bucket)
3. Create **Access Key** (for programmatic access)
4. Save the Access Key ID and Secret Access Key

---

## EC2 Deployment

### Step 1: Launch EC2 Instance

1. Go to **AWS Console → EC2 → Launch Instance**
2. **AMI**: Amazon Linux 2023 or Ubuntu 22.04
3. **Instance Type**: `t2.micro` (free tier) or `t2.small`
4. **Security Group**: Allow inbound:
   - SSH (port 22) — your IP
   - Custom TCP (port 8080) — 0.0.0.0/0
5. **Key Pair**: Create or select an existing one
6. Launch the instance

### Step 2: Connect to EC2

```bash
ssh -i your-key.pem ec2-user@<EC2_PUBLIC_IP>
# or for Ubuntu:
ssh -i your-key.pem ubuntu@<EC2_PUBLIC_IP>
```

### Step 3: Run Setup Script

```bash
# Upload and run the setup script
chmod +x deploy/ec2-setup.sh
./deploy/ec2-setup.sh

# Log out and back in for Docker group changes
exit
ssh -i your-key.pem ec2-user@<EC2_PUBLIC_IP>
```

### Step 4: Deploy the Application

```bash
# Clone your repository
git clone <your-repo-url>
cd aws-ec2-s3

# Configure environment
cp .env.example .env
nano .env  # Fill in your AWS credentials

# Deploy!
chmod +x deploy/deploy.sh
./deploy/deploy.sh
```

### Step 5: Access the Application

Open: **http://\<EC2_PUBLIC_IP\>:8080**

---

## Docker Commands

```bash
# Start all services
docker compose up -d --build

# View logs
docker compose logs -f app
docker compose logs -f mysql

# Stop all services
docker compose down

# Stop and remove volumes (reset database)
docker compose down -v

# Restart just the app
docker compose restart app

# Rebuild and restart
docker compose up -d --build app
```

---

## Troubleshooting

| Issue | Solution |
|-------|----------|
| App can't connect to MySQL | Wait for MySQL health check; check `docker compose logs mysql` |
| S3 upload fails | Verify AWS credentials in `.env`; check bucket name and region |
| Port 8080 not accessible on EC2 | Check Security Group inbound rules |
| Photos not displaying | Ensure S3 bucket policy allows public reads |
| Build fails | Run `./mvnw clean package -DskipTests` to check for errors |

---

## License

This project is for learning purposes.
