@echo off
setlocal
where java >nul 2>nul || (echo Java 21 is required. Install a Java 21 JDK first.& pause & exit /b 1)
where gradle >nul 2>nul || (echo Gradle is required. Install Gradle 9.2.1 or run the GitHub Actions build workflow.& pause & exit /b 1)
echo Building MrIvy's DOMAIN...
gradle --no-daemon build
if errorlevel 1 (echo Build failed. See the error above.& pause & exit /b 1)
echo.
echo Build complete. Your mod JAR is in build\libs\
explorer build\libs
