@echo off
echo Starting Currency Converter for Mobile Access...
echo.

echo Step 1: Starting Spring Boot Backend...
start cmd /k "cd backend && mvn spring-boot:run"

echo Step 2: Waiting for backend to start...
timeout /t 10

echo Step 3: Starting React Frontend...
start cmd /k "cd frontend && npm start"

echo Step 4: Waiting for frontend to start...
timeout /t 15

echo Step 5: Starting Ngrok Tunnel...
ngrok http 8080

echo.
echo Your mobile access URL will appear above!
echo Share the ngrok URL with your mobile device.
echo.
pause