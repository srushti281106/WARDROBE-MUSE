Write-Host "=== TEST 1: Admin Fetch Managers ==="
$managers = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/managers" -Headers @{"X-Admin-Id"=4}
$managers | ForEach-Object {
    Write-Host "Manager ID: $($_.id) | Name: $($_.fullName) | Email: $($_.email) | Store: $($_.storeName) (#$($_.storeId)) | Status: $($_.status)"
}

Write-Host "`n=== TEST 2: Boutique Manager 2 (Store 1: Downtown) Orders ==="
$m2Orders = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders?userId=2"
Write-Host "Store 1 Order Count: $($m2Orders.orders.Count)"
$m2Orders.orders | ForEach-Object {
    Write-Host "Order #$($_.orderId) | Store: $($_.storeName) | Amount: ₹$($_.totalAmount)"
}

Write-Host "`n=== TEST 3: Boutique Manager 9 (Store 2: Midtown) Orders ==="
$m9Orders = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders?userId=9"
Write-Host "Store 2 Order Count: $($m9Orders.orders.Count)"
$m9Orders.orders | ForEach-Object {
    Write-Host "Order #$($_.orderId) | Store: $($_.storeName) | Amount: ₹$($_.totalAmount)"
}

Write-Host "`n=== TEST 4: Cross-Store Access Rejection ==="
# Manager 9 (Store 2) tries to access Store 1001) details
try {
    $crossRes = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders/1001?userId=9" -Method Get
    Write-Host "UNEXPECTED: Cross-store access was allowed!" -ForegroundColor Red
} catch {
    Write-Host "EXPECTED: Cross-store access forbidden with HTTP $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
}

Write-Host "`n=== TEST 5: Deactivate Staff Account & Test Login Prevention ==="
# Deactivate Manager 10
$deact = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/managers/10/status" -Method Put -Headers @{"X-Admin-Id"=4; "Content-Type"="application/json"} -Body (@{status="Inactive"} | ConvertTo-Json)
Write-Host "Deactivation result: $($deact.message)"

# Try login as Manager 10
try {
    $loginRes = Invoke-RestMethod -Uri "http://localhost:8080/api/users/login" -Method Post -ContentType "application/json" -Body (@{email="westside@wardrobemuse.com"; password="password123"} | ConvertTo-Json)
    Write-Host "UNEXPECTED: Inactive user login succeeded!" -ForegroundColor Red
} catch {
    Write-Host "EXPECTED: Inactive user login rejected with HTTP $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
}

# Reactivate Manager 10
$react = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/managers/10/status" -Method Put -Headers @{"X-Admin-Id"=4; "Content-Type"="application/json"} -Body (@{status="Active"} | ConvertTo-Json)
Write-Host "Reactivation result: $($react.message)"
