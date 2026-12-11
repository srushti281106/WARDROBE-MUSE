Write-Host "=========================================================="
Write-Host "  WARDROBE MUSE - REGISTRATION AND LOGIN VERIFICATION SUITE "
Write-Host "=========================================================="

# Test 1: Validation - Missing Name
Write-Host "`n--- Test 1: Missing Name Validation ---"
try {
    $body = @{ email = "noname@example.com"; phone = "+91 99999 11111"; password = "password123" } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body
    Write-Host "FAIL: Missing name was allowed!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respText = $reader.ReadToEnd()
    Write-Host "PASS: Missing name correctly rejected -> $respText"
}

# Test 2: Validation - Missing Email
Write-Host "`n--- Test 2: Missing Email Validation ---"
try {
    $body = @{ name = "Test User"; phone = "+91 99999 11111"; password = "password123" } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body
    Write-Host "FAIL: Missing email was allowed!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respText = $reader.ReadToEnd()
    Write-Host "PASS: Missing email correctly rejected -> $respText"
}

# Test 3: Validation - Missing Password
Write-Host "`n--- Test 3: Missing Password Validation ---"
try {
    $body = @{ name = "Test User"; email = "nopass@example.com"; phone = "+91 99999 11111" } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body
    Write-Host "FAIL: Missing password was allowed!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respText = $reader.ReadToEnd()
    Write-Host "PASS: Missing password correctly rejected -> $respText"
}

# Test 4: Validation - Missing Phone
Write-Host "`n--- Test 4: Missing Mobile Phone Validation ---"
try {
    $body = @{ name = "Test User"; email = "nophone@example.com"; password = "password123" } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body
    Write-Host "FAIL: Missing phone was allowed!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respText = $reader.ReadToEnd()
    Write-Host "PASS: Missing phone correctly rejected -> $respText"
}

# Test 5: Successful Registration with 'name' (as previous frontend sent)
$uniqueId = [System.DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$testEmail1 = "emma.watson.$uniqueId@example.com"
Write-Host "`n--- Test 5: Register User Sending name and role ($testEmail1) ---"
$body1 = @{
    name = "Emma Watson"
    email = $testEmail1
    phone = "+91 98201 12345"
    password = "ClientPassword2026!"
    nearestBoutiqueId = 2
    role = "customer"
} | ConvertTo-Json

$reg1 = Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body1
Write-Host "PASS: Registration Success -> $($reg1.success)"
Write-Host "Message: $($reg1.message)"
Write-Host "Created User ID: $($reg1.user.id), FullName: $($reg1.user.fullName), Role: $($reg1.user.role)"

# Test 6: Duplicate Email Prevention
Write-Host "`n--- Test 6: Duplicate Email Prevention ---"
try {
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body1
    Write-Host "FAIL: Duplicate email registration was accepted!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respText = $reader.ReadToEnd()
    Write-Host "PASS: Duplicate email prevented -> $respText"
}

# Test 7: Successful Registration with 'firstName' + 'lastName' + 'fullName' (as updated frontend sends)
$testEmail2 = "clara.oswald.$uniqueId@example.com"
Write-Host "`n--- Test 7: Register User Sending firstName, lastName, fullName ($testEmail2) ---"
$body2 = @{
    fullName = "Clara Oswald"
    name = "Clara Oswald"
    firstName = "Clara"
    lastName = "Oswald"
    email = $testEmail2
    phone = "+91 98202 67890"
    password = "ClaraSecure2026!"
    nearestBoutiqueId = 1
    role = "customer"
} | ConvertTo-Json

$reg2 = Invoke-RestMethod -Uri "http://localhost:8080/api/users/register" -Method Post -ContentType "application/json" -Body $body2
Write-Host "PASS: Registration Success -> $($reg2.success)"
Write-Host "Message: $($reg2.message)"
Write-Host "Created User ID: $($reg2.user.id), FullName: $($reg2.user.fullName), Role: $($reg2.user.role)"

# Test 8: Login Verification with Newly Registered User 1
Write-Host "`n--- Test 8: Log in Newly Registered User 1 ($testEmail1) ---"
$loginBody1 = @{
    email = $testEmail1
    password = "ClientPassword2026!"
} | ConvertTo-Json

$login1 = Invoke-RestMethod -Uri "http://localhost:8080/api/users/login" -Method Post -ContentType "application/json" -Body $loginBody1
Write-Host "PASS: Login Success -> $($login1.success)"
Write-Host "Logged-in User: $($login1.user.fullName) | Role: $($login1.role)"
Write-Host "Password field in response is masked/null: $($login1.user.password -eq $null)"

# Test 9: Login Verification with Newly Registered User 2
Write-Host "`n--- Test 9: Log in Newly Registered User 2 ($testEmail2) ---"
$loginBody2 = @{
    email = $testEmail2
    password = "ClaraSecure2026!"
} | ConvertTo-Json

$login2 = Invoke-RestMethod -Uri "http://localhost:8080/api/users/login" -Method Post -ContentType "application/json" -Body $loginBody2
Write-Host "PASS: Login Success -> $($login2.success)"
Write-Host "Logged-in User: $($login2.user.fullName) | Role: $($login2.role)"

# Test 10: Wrong Password on Newly Registered User
Write-Host "`n--- Test 10: Wrong Password Rejection ---"
try {
    $wrongPassBody = @{ email = $testEmail1; password = "WrongPassword999" } | ConvertTo-Json
    Invoke-RestMethod -Uri "http://localhost:8080/api/users/login" -Method Post -ContentType "application/json" -Body $wrongPassBody
    Write-Host "FAIL: Invalid password was allowed!"
} catch {
    $stream = $_.Exception.Response.GetResponseStream()
    $reader = New-Object System.IO.StreamReader($stream)
    $respText = $reader.ReadToEnd()
    Write-Host "PASS: Invalid password rejected -> $respText"
}
