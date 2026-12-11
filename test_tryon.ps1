$jsonBody = @{
    userId = 1
    productId = 1
    category = "one-pieces"
    photoData = "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQEASABIAAD/2wBDAP//////////////////////////////////////////////////////////////////////////////////////wgALCAABAAEBAREA/8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABPxA="
} | ConvertTo-Json

Write-Host "Sending Try-On Request..."
$res = Invoke-RestMethod -Uri "http://localhost:8080/api/try-on/submit" -Method Post -Body $jsonBody -ContentType "application/json"
$res | ConvertTo-Json
