$randomNum = Get-Random
$regBody = @{
    fullName = "Test Customer Verification"
    email = "customer_test_$randomNum@example.com"
    password = "password123"
    phone = "+91 98765 43210"
    role = "admin"
} | ConvertTo-Json

Write-Host "Registering user with attempted role='admin'..."
$resp = Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -Body $regBody -ContentType "application/json"
Write-Host "Success:" $resp.success
Write-Host "Assigned Role:" $resp.user.role
Write-Host "User ID:" $resp.user.userId
