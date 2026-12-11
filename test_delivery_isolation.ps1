Write-Host "=== TEST 1: Delivery Partner 101 (Alex Reynolds, User 3) Assignments ==="
$p101Res = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments?userId=3"
Write-Host "Partner 101 Assignment Count: $($p101Res.assignments.Count)"
$p101Res.assignments | ForEach-Object {
    Write-Host "Delivery ID: $($_.deliveryId) | Order: #$($_.orderId) | Store: $($_.storeName) | Status: $($_.deliveryStatus) | Rider: $($_.partnerName)"
}

Write-Host "`n=== TEST 2: Delivery Partner 102 (Maya Chen, User 11) Assignments ==="
$p102Res = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments?userId=11"
Write-Host "Partner 102 Assignment Count: $($p102Res.assignments.Count)"
$p102Res.assignments | ForEach-Object {
    Write-Host "Delivery ID: $($_.deliveryId) | Order: #$($_.orderId) | Store: $($_.storeName) | Status: $($_.deliveryStatus) | Rider: $($_.partnerName)"
}

Write-Host "`n=== TEST 3: Status Transition Update by Assigned Rider ==="
if ($p101Res.assignments.Count -gt 0) {
    $firstDel = $p101Res.assignments[0]
    $delId = $firstDel.deliveryId
    $updateRes = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments/$delId/status?userId=3" -Method Put -ContentType "application/json" -Body (@{status="Out for Delivery"} | ConvertTo-Json)
    Write-Host "Status updated by Rider 101: $($updateRes.message)"
}

Write-Host "`n=== TEST 4: Cross-Partner Security Rejection ==="
# Partner 102 (User 11) attempts to update Partner 101's delivery
try {
    $crossRes = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments/$delId/status?userId=11" -Method Put -ContentType "application/json" -Body (@{status="Delivered"} | ConvertTo-Json)
    Write-Host "UNEXPECTED: Cross-partner update was allowed!" -ForegroundColor Red
} catch {
    Write-Host "EXPECTED: Cross-partner update rejected with HTTP $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
}

Write-Host "`n=== TEST 5: Deactivate Delivery Partner & Test Login Prevention ==="
$deact = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/partners/103/status" -Method Put -Headers @{"X-Admin-Id"=4; "Content-Type"="application/json"} -Body (@{status="Inactive"} | ConvertTo-Json)
Write-Host "Partner 103 Deactivation: $($deact.message)"

# Try login as Partner 103 (User 12, david@musedelivery.com)
try {
    $loginRes = Invoke-RestMethod -Uri "http://localhost:8080/api/users/login" -Method Post -ContentType "application/json" -Body (@{email="david@musedelivery.com"; password="password123"} | ConvertTo-Json)
    Write-Host "UNEXPECTED: Inactive courier login succeeded!" -ForegroundColor Red
} catch {
    Write-Host "EXPECTED: Inactive courier login rejected with HTTP $($_.Exception.Response.StatusCode.value__)" -ForegroundColor Green
}

# Reactivate Partner 103
$react = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/partners/103/status" -Method Put -Headers @{"X-Admin-Id"=4; "Content-Type"="application/json"} -Body (@{status="Active"} | ConvertTo-Json)
Write-Host "Partner 103 Reactivation: $($react.message)"
