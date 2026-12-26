# Requires PowerShell 7. Run against a local Book API instance.
#Requires -Version 7.0
$ErrorActionPreference = 'Stop'
$url = 'http://localhost:8080/api/books'

function Invoke-BookCheck($Method, $Expected, $Body = $null, $Suffix = '') {
    $options = @{
        Uri = "$url$Suffix"
        Method = $Method
        SkipHttpErrorCheck = $true
        TimeoutSec = 15
    }
    if ($null -ne $Body) {
        $options.ContentType = 'application/json; charset=utf-8'
        $options.Body = ConvertTo-Json -InputObject $Body
    }
    $response = Invoke-WebRequest @options
    if ($response.StatusCode -ne $Expected) {
        throw "Expected $Expected, got $($response.StatusCode): $($response.Content)"
    }
    Write-Host "PASS $Method $url$Suffix $Expected $($response.Content)"
    if ($response.Content) { ConvertFrom-Json -InputObject $response.Content }
}

$sample = @{ title = 'Open: An Autobiography'; author = 'Andre Agassi'; isbn = '9780307388407'; publishedYear = 2010 }
$null = Invoke-BookCheck GET 200
foreach ($field in 'title', 'author') {
    foreach ($value in @('', '   ', $null)) {
        $invalid = $sample.Clone()
        $invalid[$field] = $value
        $problem = Invoke-BookCheck POST 400 $invalid
        if ($problem.message -notmatch $field) { throw "Missing reason for invalid $field" }
    }
}
$created = Invoke-BookCheck POST 201 $sample
if ($null -eq $created.id) { throw 'Missing book ID' }
$path = '/' + $created.id
try {
    $books = @(Invoke-BookCheck GET 200)
    if ($books.id -notcontains $created.id) { throw 'Book missing from list' }
} finally {
    $null = Invoke-BookCheck DELETE 204 -Suffix $path
}
$null = Invoke-BookCheck DELETE 404 -Suffix $path
$remaining = @(Invoke-BookCheck GET 200)
if ($remaining.id -contains $created.id) { throw 'Book still exists' }
Write-Host 'All 12 checks passed.' -ForegroundColor Green
