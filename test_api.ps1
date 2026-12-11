Write-Host "=== 1. Products API ==="
$p = Invoke-RestMethod -Uri "http://localhost:8080/api/products" -Method Get
Write-Host "Loaded $($p.Count) products. Sample: $($p[0].name) -> $($p[0].image)"

Write-Host "=== 2. Customer Login ==="
$custBody = @{ email = "sophia@wardrobemuse.com"; password = "password123" } | ConvertTo-Json
$cust = Invoke-RestMethod -Uri "http://localhost:8080/api/users/login" -Method Post -ContentType "application/json" -Body $custBody
Write-Host "Customer login: $($cust.success) | role: $($cust.role) | user: $($cust.user.name)"

Write-Host "=== 3. Admin Login ==="
$admBody = @{ email = "admin@wardrobemuse.com"; password = "password123" } | ConvertTo-Json
$adm = Invoke-RestMethod -Uri "http://localhost:8080/api/users/admin-login" -Method Post -ContentType "application/json" -Body $admBody
Write-Host "Admin login: $($adm.success) | role: $($adm.role)"

Write-Host "=== 4. Manager Login ==="
$mgrBody = @{ email = "manager@downtownboutique.com"; password = "password123" } | ConvertTo-Json
$mgr = Invoke-RestMethod -Uri "http://localhost:8080/api/users/manager-login" -Method Post -ContentType "application/json" -Body $mgrBody
Write-Host "Manager login: $($mgr.success) | role: $($mgr.role) | storeId: $($mgr.store.storeId) | store: $($mgr.store.name)"

Write-Host "=== 5. Delivery Partner Login ==="
$delBody = @{ email = "alex@musedelivery.com"; password = "password123" } | ConvertTo-Json
$del = Invoke-RestMethod -Uri "http://localhost:8080/api/users/delivery-login" -Method Post -ContentType "application/json" -Body $delBody
Write-Host "Delivery login: $($del.success) | partner: $($del.deliveryPartner.name) | vehicle: $($del.deliveryPartner.vehicleType)"

Write-Host "=== 6. Admin Statistics ==="
$adminOverview = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/stats?adminId=4" -Method Get
Write-Host "Admin KPI: Total Users=$($adminOverview.totalUsers), Boutiques=$($adminOverview.totalBoutiques), Products=$($adminOverview.totalProducts), Orders=$($adminOverview.totalOrders), TotalSales=$($adminOverview.totalSales)"

Write-Host "=== 7. Manager Store Data ==="
$storeData = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/store?userId=2" -Method Get
$storeProds = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/products?userId=2" -Method Get
$storeOrders = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders?userId=2" -Method Get
Write-Host "Manager Boutique: $($storeData.store.name) | Products: $($storeProds.products.Count) | Orders: $($storeOrders.orders.Count)"

Write-Host "=== 8. Delivery Partner Assignments ==="
$delProfile = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/profile?userId=3" -Method Get
$delData = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments?userId=3" -Method Get
Write-Host "Delivery Partner: $($delProfile.partner.name) (Vehicle: $($delProfile.partner.vehicleType)) | Assigned Deliveries: $($delData.assignments.Count)"

Write-Host "=== 9. Smart Visual Try-On Submission ==="
$pixel = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
$tryonBody = @{ userId = 1; productId = 1; photoData = "data:image/png;base64,$pixel" } | ConvertTo-Json
$tryon = Invoke-RestMethod -Uri "http://localhost:8080/api/try-on/submit" -Method Post -ContentType "application/json" -Body $tryonBody
Write-Host "TryOn Result: success=$($tryon.success) | requestId=$($tryon.requestId) | status=$($tryon.status) | inputImage=$($tryon.inputImage) | isPrototype=$($tryon.isPrototype)"

Write-Host "=== 10. Smart Visual Try-On History ==="
$hist = Invoke-RestMethod -Uri "http://localhost:8080/api/try-on/history?userId=1" -Method Get
Write-Host "TryOn History Count: $($hist.Count)"

Write-Host "=== 11. Role Authorization Guard Security Tests ==="
try {
    $res = Invoke-RestMethod -Uri "http://localhost:8080/api/admin/stats?adminId=1" -Method Get
    Write-Host "ALERT: Customer was granted access to Admin stats!"
} catch {
    Write-Host "PASS: Customer blocked from Admin Stats -> $($_.Exception.Message)"
}

try {
    $res = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments?userId=2" -Method Get
    Write-Host "ALERT: Manager was granted access to Delivery partner assignments!"
} catch {
    Write-Host "PASS: Manager blocked from Delivery assignments -> $($_.Exception.Message)"
}

try {
    $res = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/store?userId=3" -Method Get
    Write-Host "ALERT: Delivery partner was granted access to Manager store data!"
} catch {
    Write-Host "PASS: Delivery partner blocked from Manager store -> $($_.Exception.Message)"
}

Write-Host "=== 12. HTTP Static Page Accessibility Checks ==="
$pages = @("index.html", "products.html", "login.html", "register.html", "admin-login.html", "admin-dashboard.html", "manager-login.html", "manager-dashboard.html", "delivery-login.html", "delivery-dashboard.html", "ai-recommendation.html", "cart.html", "checkout.html", "order-tracking.html", "profile.html")
foreach ($p in $pages) {
    try {
        $res = Invoke-WebRequest -Uri "http://localhost:8080/$p" -UseBasicParsing
        Write-Host "PASS: [HTTP $($res.StatusCode)] $p ($($res.RawContentLength) bytes)"
    } catch {
        Write-Host "FAIL: $p -> $($_.Exception.Message)"
    }
}
