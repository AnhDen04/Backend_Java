$BASE = "http://localhost:8080/api"
$TOKEN_USER = ""
$TOKEN_ADMIN = ""

function Print-Header($title) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  $title" -ForegroundColor Cyan
    Write-Host "========================================" -ForegroundColor Cyan
}

function Print-Step($step) {
    Write-Host ""
    Write-Host ">> $step" -ForegroundColor Yellow
}

function Invoke-Api($method, $url, $body=$null, $token=$null) {
    $headers = @{ "Content-Type" = "application/json" }
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    try {
        if ($body) {
            return Invoke-RestMethod -Method $method -Uri $url -Headers $headers -Body ($body | ConvertTo-Json) -ErrorAction Stop
        } else {
            return Invoke-RestMethod -Method $method -Uri $url -Headers $headers -ErrorAction Stop
        }
    } catch {
        Write-Host "LOI: $($_.Exception.Response.StatusCode) - $($_.Exception.Message)" -ForegroundColor Red
        return $null
    }
}

Print-Header "1. AUTH"

Print-Step "Dang ky USER"
Invoke-Api "POST" "$BASE/auth/register" @{username="user01";password="123456";email="user01@gmail.com"} | ConvertTo-Json

Print-Step "Dang ky ADMIN"
Invoke-Api "POST" "$BASE/auth/register" @{username="admin01";password="123456";email="admin01@gmail.com"} | ConvertTo-Json

Print-Step "Dang nhap USER - lay token"
$resUser = Invoke-Api "POST" "$BASE/auth/login" @{username="user01";password="123456"}
$TOKEN_USER = $resUser.token
Write-Host "TOKEN_USER OK: $($TOKEN_USER.Substring(0,[Math]::Min(30,$TOKEN_USER.Length)))..." -ForegroundColor Green

Print-Step "Dang nhap ADMIN - lay token"
$resAdmin = Invoke-Api "POST" "$BASE/auth/login" @{username="admin01";password="123456"}
$TOKEN_ADMIN = $resAdmin.token
Write-Host "TOKEN_ADMIN OK: $($TOKEN_ADMIN.Substring(0,[Math]::Min(30,$TOKEN_ADMIN.Length)))..." -ForegroundColor Green

Print-Header "2. PRODUCTS"

Print-Step "GET /api/products - danh sach (public)"
Invoke-Api "GET" "$BASE/products" | ConvertTo-Json

Print-Step "POST /api/products - tao san pham (ADMIN)"
$resProduct = Invoke-Api "POST" "$BASE/products" @{name="Test Sneaker";price=500000;description="Giay test";stockQuantity=10} $TOKEN_ADMIN
$PRODUCT_ID = $resProduct.id
Write-Host "Tao san pham ID=$PRODUCT_ID" -ForegroundColor Green
$resProduct | ConvertTo-Json

Print-Step "GET /api/products/$PRODUCT_ID - chi tiet + tang viewCount"
Invoke-Api "GET" "$BASE/products/$PRODUCT_ID" | ConvertTo-Json

Print-Step "PUT /api/products/$PRODUCT_ID - cap nhat (ADMIN)"
Invoke-Api "PUT" "$BASE/products/$PRODUCT_ID" @{name="Test Sneaker UPDATED";price=699000;description="Da cap nhat";stockQuantity=20} $TOKEN_ADMIN | ConvertTo-Json

Print-Step "POST san pham KHONG token - phai bao 403"
Invoke-Api "POST" "$BASE/products" @{name="Hack";price=1;description="no auth";stockQuantity=1}

Print-Step "POST san pham bang TOKEN USER - phai bao 403"
Invoke-Api "POST" "$BASE/products" @{name="Hack";price=1;description="user cannot";stockQuantity=1} $TOKEN_USER

Print-Header "3. COMMENTS"

Print-Step "GET comments cua san pham (public)"
Invoke-Api "GET" "$BASE/comments/product/$PRODUCT_ID" | ConvertTo-Json

Print-Step "POST comment (can dang nhap)"
$resComment = Invoke-Api "POST" "$BASE/comments" @{productId=$PRODUCT_ID;content="San pham rat tot!"} $TOKEN_USER
$COMMENT_ID = $resComment.id
Write-Host "Comment ID=$COMMENT_ID" -ForegroundColor Green
$resComment | ConvertTo-Json

Print-Step "PUT sua comment"
Invoke-Api "PUT" "$BASE/comments/$COMMENT_ID" @{productId=$PRODUCT_ID;content="Da chinh sua!"} $TOKEN_USER | ConvertTo-Json

Print-Step "DELETE comment"
Invoke-Api "DELETE" "$BASE/comments/$COMMENT_ID" $null $TOKEN_USER

Print-Header "4. SEARCH - Elasticsearch"

Print-Step "Tim kiem qua ES: keyword=Test"
Invoke-Api "GET" "$BASE/search/products?keyword=Test" | ConvertTo-Json

Print-Step "Tim kiem qua gRPC: keyword=Test"
Invoke-Api "GET" "$BASE/search/products/grpc?keyword=Test" | ConvertTo-Json

Print-Header "5. REDIS"

Print-Step "Luu vao Redis"
Invoke-Api "GET" "$BASE/redis-test/save"

Print-Step "Doc tu Redis"
Invoke-Api "GET" "$BASE/redis-test/get"

Print-Header "6. DELETE PRODUCT - Kafka sync ES"

Print-Step "Xoa san pham ID=$PRODUCT_ID (ADMIN)"
Invoke-Api "DELETE" "$BASE/products/$PRODUCT_ID" $null $TOKEN_ADMIN
Write-Host "Da xoa! Kiem tra log terminal thay [ES] xoa document" -ForegroundColor Yellow

Start-Sleep -Seconds 2
Print-Step "Search lai - san pham khong con trong ES"
Invoke-Api "GET" "$BASE/search/products?keyword=Test Sneaker" | ConvertTo-Json

Print-Header "XONG - Kiem tra log terminal!"


