<#
.SYNOPSIS
  Sets the environment variables the inventory app and the tests need, for this
  PowerShell window only. Passwords are typed in (hidden) each time and never saved.

.EXAMPLE
  . .\scripts\set-dev-env.ps1 -SqlServer sqa-sql-vihini
  (note the leading dot + space: it "dot-sources" the script so the variables stay in your window)
#>
param(
    [Parameter(Mandatory)] [string] $SqlServer,          # server name without .database.windows.net
    [string] $Database = "inventorydb",
    [string] $TestUser = "qa-user"
)

function Read-Secret([string] $prompt) {
    $secure = Read-Host -Prompt $prompt -AsSecureString
    return [System.Net.NetworkCredential]::new("", $secure).Password
}

$env:DB_URL = "jdbc:sqlserver://$SqlServer.database.windows.net:1433;database=$Database;" +
              "encrypt=true;trustServerCertificate=false;hostNameInCertificate=*.database.windows.net;loginTimeout=30"

# The app's database user
$env:DB_USER = "inventory_app"
$env:DB_PASSWORD = Read-Secret "Password of database user inventory_app"

# The tests' database user
$env:QA_DB_USER = "qa_tests"
$env:QA_DB_PASSWORD = Read-Secret "Password of database user qa_tests"

# The app seeds this login at startup; the tests log in with it
$env:TEST_USER = $TestUser
$env:TEST_USER_PASSWORD = Read-Secret "Choose a password for app login '$TestUser'"

Write-Host "Environment set for this window (DB: $SqlServer/$Database, login: $TestUser)." -ForegroundColor Green
