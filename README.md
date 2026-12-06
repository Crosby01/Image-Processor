https://roadmap.sh/projects/image-processing-service

# Image Processor

A RESTful image processing API built with Java and Spring Boot. It allows authenticated users to upload, retrieve, and transform images through HTTP endpoints.

## Features

- **User authentication:** Registration and login using JWT-based authentication.
- **Image uploads:** Upload images through the REST API.
- **Image retrieval:** Retrieve uploaded images and their associated metadata.
- **Image transformations:** Resize, crop, rotate, flip, compress, and convert image formats.
- **Image filters:** Apply image filters such as grayscale, sepia, and invert.
- **Watermarks:** Apply preset and custom text watermarks.
- **Image storage:** Store original image files in Supabase Storage.
- **Metadata management:** Store image metadata in PostgreSQL.
- **On-demand processing:** Process requested transformations in memory while preserving the original uploaded image.

## Tech Stack

| Technology       | Purpose                          |
| ---------------- | -------------------------------- |
| Java 17          | Programming language             |
| Spring Boot      | Backend application framework    |
| Spring Security  | Application security             |
| JWT              | Authentication and authorization |
| PostgreSQL       | Relational database              |
| Supabase Storage | Image file storage               |
| Maven            | Dependency and build management  |
| Thumbnailator    | Image processing                 |
| Postman          | API testing                      |

## Architecture

Image Processor separates image metadata from image file storage.

- PostgreSQL stores user information and image metadata.
- Supabase Storage stores the original image files.
- Spring Boot handles authentication, API requests, and image processing.
- Transformations are performed on demand in memory. The original image remains unchanged, and generated derivatives are not stored by default.

## Getting Started

### Prerequisites

- Java 17
- Maven
- PostgreSQL
- A Supabase project with a configured Storage bucket

### Installation

Clone the repository:

```bash
git clone https://github.com/Crosby01/Image-Processor.git
```

Navigate into the project:

```bash
cd Image-Processor
```

Configure your environment variables and application properties using the provided `.env.example` as a reference.

Your local `.env` should contain your actual configuration values. Do not commit this file.

Ensure your PostgreSQL database and Supabase Storage bucket are configured before starting the application.

### Run the application

```bash
mvn spring-boot:run
```

The application will start using the configured Spring Boot server settings.

## API Testing

You can test the API using Postman.

The application supports authentication and protected image operations.

Known endpoints include:

| Method | Endpoint             | Purpose                              |
| ------ | -------------------- | ------------------------------------ |
| POST   | `/api/auth/register` | Register a user                      |
| POST   | `/api/auth/login`    | Authenticate a user                  |
| POST   | `/api/images/upload` | Upload an image                      |
| GET    | `/api/images`        | Retrieve authenticated user's images |

Protected endpoints require a valid JWT:

```http
Authorization: Bearer <your-token>
```

## Testing

Run the automated test suite:

```bash
mvn test
```

For a clean build and test:

```bash
mvn clean test
```

To create a packaged application:

```bash
mvn clean package
```

The project has successfully completed its current automated test suite.

## Security

- JWT-based authentication protects private image operations.
- Sensitive configuration values should be supplied through environment variables.
- Real secrets and credentials must never be committed to version control.

## Future Improvements

Potential areas for future development include:

- Centralized exception handling.
- Performance and load testing.
- Image processing optimization and caching.
- Expanded automated integration testing.
- Deployment and CI/CD automation.

## Author

**Victor Irem**

GitHub: [https://github.com/Crosby01](https://github.com/Crosby01)

Portfolio: [https://victor-irem.lovable.app](https://victor-irem.lovable.app)

---

