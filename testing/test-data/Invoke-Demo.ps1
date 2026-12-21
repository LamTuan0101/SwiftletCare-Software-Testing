param(
    [string]$BaseUrl = 'http://localhost:8080',
    [string]$DeviceCode = 'SIM-002'
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($env:DEMO_OWNER_PASSWORD)) {
    throw 'Set DEMO_OWNER_PASSWORD to the password used on first demo startup.'
}

$login = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/v1/auth/login" `
    -ContentType 'application/json' -Body (@{
        email = 'owner@demo.test'
        password = $env:DEMO_OWNER_PASSWORD
    } | ConvertTo-Json)
$headers = @{ Authorization = "Bearer $($login.accessToken)" }

$houses = (Invoke-RestMethod -Uri "$BaseUrl/api/v1/houses" -Headers $headers).items
$house = $houses | Where-Object name -eq 'Nhà yến Demo 2' | Select-Object -First 1
if (!$house) { throw 'Demo House 2 was not found.' }

$zone = (Invoke-RestMethod -Uri "$BaseUrl/api/v1/houses/$($house.id)/zones" -Headers $headers).items |
    Select-Object -First 1
$devices = (Invoke-RestMethod -Uri "$BaseUrl/api/v1/zones/$($zone.id)/devices" -Headers $headers).items
if (!($devices | Where-Object deviceId -eq $DeviceCode)) {
    throw 'The selected device must belong to Demo House 2.'
}

foreach ($sample in 1..3) {
    $payload = @{
        event_id = "DEMO-$([guid]::NewGuid().ToString('N'))"
        device_id = $DeviceCode
        timestamp = [DateTimeOffset]::UtcNow.ToString('o')
        temperature = 38
        humidity = 75
        co2 = 500
        light = 100
        sensor_status = 'OK'
    } | ConvertTo-Json

    $result = Invoke-RestMethod -Method Post -Uri "$BaseUrl/api/simulation/telemetry" `
        -Headers $headers -ContentType 'application/json' -Body $payload
    if (!$result.inserted) { throw 'Expected a new telemetry row.' }
}

$alerts = Invoke-RestMethod -Uri "$BaseUrl/api/v1/alerts?houseId=$($house.id)&zoneId=$($zone.id)" -Headers $headers
$alerts.items | Where-Object type -eq 'ENV_THRESHOLD' |
    Select-Object id, type, status, message, createdAt
