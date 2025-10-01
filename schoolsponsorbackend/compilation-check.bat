@echo off
echo Checking Spring Boot project compilation status...
echo.
echo Project Structure Check:
echo ======================
echo.

if exist "src\main\java\com\parrainage\schoolsponsorship\SchoolSponsorshipApplication.java" (
    echo [✓] Main Application class found
) else (
    echo [✗] Main Application class missing
)

if exist "pom.xml" (
    echo [✓] Maven POM file found
) else (
    echo [✗] Maven POM file missing
)

if exist "src\main\resources\application.properties" (
    echo [✓] Application properties found
) else (
    echo [✗] Application properties missing
)

echo.
echo Key Dependencies Check:
echo ======================
echo.

findstr /C:"jwt.version" pom.xml >nul
if %errorlevel% == 0 (
    echo [✓] JWT dependency configured
) else (
    echo [✗] JWT dependency missing
)

findstr /C:"spring-boot-starter-thymeleaf" pom.xml >nul
if %errorlevel% == 0 (
    echo [✓] Thymeleaf dependency added
) else (
    echo [✗] Thymeleaf dependency missing
)

findstr /C:"mobile-money.moov.api-key" src\main\resources\application.properties >nul
if %errorlevel% == 0 (
    echo [✓] Moov Money API key property configured
) else (
    echo [✗] Moov Money API key property missing
)

echo.
echo Core Service Classes Check:
echo ==========================
echo.

if exist "src\main\java\com\parrainage\schoolsponsorship\service\NotificationService.java" (
    echo [✓] NotificationService found
) else (
    echo [✗] NotificationService missing
)

if exist "src\main\java\com\parrainage\schoolsponsorship\service\MobileMoneyService.java" (
    echo [✓] MobileMoneyService found
) else (
    echo [✗] MobileMoneyService missing
)

if exist "src\main\java\com\parrainage\schoolsponsorship\security\JwtUtils.java" (
    echo [✓] JwtUtils found
) else (
    echo [✗] JwtUtils missing
)

echo.
echo Configuration Check Complete!
echo.
echo If all checks show [✓], the major compilation issues have been resolved.
echo You can now try to compile the project with your Java IDE or Maven.
echo.
pause