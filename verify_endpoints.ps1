$urls = @(
    'http://localhost:8080/index.html',
    'http://localhost:8080/ai-recommendation.html?tab=virtualFitting',
    'http://localhost:8080/admin-dashboard.html',
    'http://localhost:8080/manager-dashboard.html',
    'http://localhost:8080/delivery-dashboard.html',
    'http://localhost:8080/css/style.css',
    'http://localhost:8080/api/try-on/config',
    'http://localhost:8080/api/products',
    'http://localhost:8080/images/dress-01.jpg',
    'http://localhost:8080/images/gown.jpg'
)

foreach ($url in $urls) {
    try {
        $res = Invoke-WebRequest -Uri $url -Method Head -UseBasicParsing
        Write-Host "[OK] $($res.StatusCode) - $url"
    } catch {
        Write-Host "[FAIL] $url - $($_.Exception.Message)"
    }
}
