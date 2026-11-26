# Uploads in /static

- Current risk (uploads in /static)
- Proposed fix (move to /var/uploads, use WebConfig)
- Status: "Pending"
- Impact: High
- Reference: Link to this discussion

```
com.app
├── Application.java
├── config/WebConfig.java
├── controller/
└── service/
```

> Moving uploads to /var/uploads makes them inaccessible by default, in order to serve them securely use WebMvcConfigurer to expose the directory:

### `WebConfig.java`
```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/user-img/**")
                .addResourceLocations("file:/var/uploads/userImg/");
    }
}
```

Or serve files securely via controller:

```java
@GetMapping("/user-img/{filename}")
public ResponseEntity<Resource> serveFile(@PathVariable String filename) {
    // Apply security checks, authentication, etc.
    Path filePath = Paths.get("/var/uploads/userImg/", filename);
    Resource resource = new FileSystemResource(filePath);
    return ResponseEntity.ok()
        .header(HttpHeaders.CONTENT_TYPE, "image/jpeg")
        .body(resource);
}   
```

Then in Thymeleaf:

```html
<img th:src="@{/user-img/{filename}(filename=${account.profilePicture})}" />
```

## Use a controller when you need:

- Authentication/authorization checks
- Logging of file access
- Conditional responses (e.g., watermarking, rate limiting) 

For public profile images, WebMvcConfigurer with addResourceHandlers() is simpler and sufficient. 

Choose:

- ✅ Controller: For secure, dynamic file serving
- ✅ WebMvcConfigurer: For public, static file serving 

Mix both approaches:

✅ Use WebMvcConfigurer with addResourceHandlers() for public files (e.g., user profile images)
→ Served directly, efficiently, without controller overhead 
✅ Use a controller endpoint for private files (e.g., user-uploaded private documents)
→ Enforce authentication, ownership checks, logging, and access control 
This hybrid approach is secure, scalable, and follows Spring Boot best practices.

## 🛠 File Upload Security
- **Risk**: Relying on client-provided MIME types allows spoofing
- **Fix**: Use Apache Tika to detect type from file content
- **Status**: Pending
- **Impact**: High
- **Example**:
  ```java
  Tika tika = new Tika();
  String mimeType = tika.detect(inputStream);
  ```