<#
.SYNOPSIS
  Sets the environment variables the inventory app and/or the tests need, for THIS
  PowerShell window only. Passwords are typed in hidden prompts each time and never
  saved to disk, to the repo or to the chat.

.PARAMETER For
  App   : the window that runs the app      (DB_URL, DB_USER, DB_PASSWORD, TEST_USER, TEST_USER_PASSWORD)
  Tests : the window that runs the tests    (DB_URL, QA_DB_USER, QA_DB_PASSWORD, TEST_USER, TEST_USER_PASSWORD)
  Both  : one window for everything (default)

.EXAMPLE
  . .\scripts\set-dev-env.ps1 -SqlServer sqa-sql-vihini -For App
  . .\scripts\set-dev-env.ps1 -SqlServer sqa-sql-vihini -For Tests
  (note the leading dot + space: it "dot-sources" the script so the variables stay in your window)
#>
param(
    [Parameter(Mandatory)] [string] $SqlServer,   # "sqa-sql-vihini" or "sqa-sql-vihini.database.windows.net"
    [ValidateSet("App", "Tests", "Both")] [string] $For = "Both",
    [string] $Database = "inventorydb",
    [string] $TestUser = "qa-user"
)

function Read-Secret([string] $prompt) {
    $secure = Read-Host -Prompt $prompt -AsSecureString
    $plain = [System.Net.NetworkCredential]::new("", $secure).Password
    if ([string]::IsNullOrEmpty($plain)) { throw "Empty value for: $prompt" }
    return $plain
}

# Accept the full host name too: keep only the server part.
$server = $SqlServer.Trim().ToLower() -replace '\.database\.windows\.net$', ''
$sqlHost = "$server.database.windows.net"

# Quick network check. Note: this proves port 1433 is reachable, NOT that the firewall
# allows your IP (Azure rejects a blocked IP only at login, with a clear message).
$reachable = Test-NetConnection -ComputerName $sqlHost -Port 1433 -InformationLevel Quiet -WarningAction SilentlyContinue
if (-not $reachable) {
    Write-Warning "Cannot reach ${sqlHost}:1433. Check the server name, or your network may block port 1433 (common on campus Wi-Fi; try a phone hotspot)."
}

$env:DB_URL = "jdbc:sqlserver://${sqlHost}:1433;database=$Database;" +
              "encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30"
$env:TEST_USER = $TestUser

if ($For -in "App", "Both") {
    $env:DB_USER = "inventory_app"
    $env:DB_PASSWORD = Read-Secret "Password of database user inventory_app"
}
if ($For -in "Tests", "Both") {
    $env:QA_DB_USER = "qa_tests"
    $env:QA_DB_PASSWORD = Read-Secret "Password of database user qa_tests"
}
# Both windows need it: the app seeds this login from it, the tests log in with it.
$env:TEST_USER_PASSWORD = Read-Secret "Password for app login '$TestUser' (same value in both windows)"

Write-Host "Set for this window ($For): DB $server/$Database, login '$TestUser'." -ForegroundColor Green
