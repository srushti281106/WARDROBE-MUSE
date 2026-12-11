Write-Host "================================================="
Write-Host " 1. TESTING GET /api/stores (Local Boutiques)"
Write-Host "================================================="
$stores = Invoke-RestMethod -Uri "http://localhost:8080/api/stores"
foreach ($st in $stores) {
    Write-Host ("Store ID: {0} | Name: {1} | Phone: {2} | Radius: {3}km" -f $st.id, $st.name, $st.phone, $st.deliveryRadiusKm)
    Write-Host ("  Address: {0}, {1} ({2})" -f $st.address, $st.city, $st.pincode)
}

Write-Host "`n================================================="
Write-Host " 2. TESTING GET /api/stores/1 (Velvet Silk Boutique)"
Write-Host "================================================="
$s1 = Invoke-RestMethod -Uri "http://localhost:8080/api/stores/1"
Write-Host ("Store 1 Name: {0}" -f $s1.name)
Write-Host ("Store 1 Manager: {0}" -f $s1.managerName)
Write-Host ("Store 1 Phone: {0}" -f $s1.phone)

Write-Host "`n================================================="
Write-Host " 3. TESTING GET /api/stores/1/products (Store Inventory)"
Write-Host "================================================="
$p1 = Invoke-RestMethod -Uri "http://localhost:8080/api/stores/1/products"
Write-Host ("Store 1 has {0} products linked in database" -f $p1.Count)
foreach ($p in ($p1 | Select-Object -First 3)) {
    Write-Host (" - Product #{0}: {1} | Brand: {2} | Price: Rs.{3} | Stock: {4}" -f $p.productId, $p.name, $p.brand, $p.price, $p.stock)
}

Write-Host "`n================================================="
Write-Host " 4. TESTING BOUTIQUE MANAGER ISOLATION (3 STORES)"
Write-Host "================================================="
$m1 = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/store" -Headers @{ "X-Manager-Id" = "2" }
$m1Orders = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders" -Headers @{ "X-Manager-Id" = "2" }
Write-Host ("Manager 1 (User 2): Store: '{0}' | Orders: {1}" -f $m1.store.name, $m1Orders.orders.Count)

$m2 = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/store" -Headers @{ "X-Manager-Id" = "9" }
$m2Orders = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders" -Headers @{ "X-Manager-Id" = "9" }
Write-Host ("Manager 2 (User 9): Store: '{0}' | Orders: {1}" -f $m2.store.name, $m2Orders.orders.Count)

$m3 = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/store" -Headers @{ "X-Manager-Id" = "10" }
$m3Orders = Invoke-RestMethod -Uri "http://localhost:8080/api/manager/orders" -Headers @{ "X-Manager-Id" = "10" }
Write-Host ("Manager 3 (User 10): Store: '{0}' | Orders: {1}" -f $m3.store.name, $m3Orders.orders.Count)

Write-Host "`n================================================="
Write-Host " 5. TESTING DELIVERY PARTNER ISOLATION"
Write-Host "================================================="
$dp1 = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/assignments" -Headers @{ "X-Partner-Id" = "3" }
$dp1Profile = Invoke-RestMethod -Uri "http://localhost:8080/api/delivery/profile" -Headers @{ "X-Partner-Id" = "3" }
Write-Host ("Partner (User 3): Name: {0} | Vehicle: {1} | Assigned Runs: {2}" -f $dp1Profile.partner.name, $dp1Profile.partner.vehicle, $dp1.assignments.Count)

Write-Host "`n================================================="
Write-Host " 6. TESTING FRONTEND LOCAL SHOP SEARCH"
Write-Host "================================================="
$indexHtml = Get-Content -Raw "D:\UDP\wardrobe_muse\index.html"
$hasFeaturedBoutiques = $indexHtml.Contains("Featured Local Boutiques")
$hasLocalSearch = $indexHtml.Contains("Search local styles & boutiques")
Write-Host ("Featured Local Boutiques section in index.html: {0}" -f $hasFeaturedBoutiques)
Write-Host ("Local search placeholder in index.html: {0}" -f $hasLocalSearch)
