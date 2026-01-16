# Script de nettoyage de la base de données - Supprime tous les clients sauf l'admin
# Usage: .\clean-database.ps1
# OU : .\clean-database.ps1 -User "root" -Password "votre_password" -Database "ega_backing"

param(
    [string]$User = "root",
    [string]$Password = "feiderusprime",
    [string]$Database = "ega_backing",
    [string]$Host = "localhost",
    [string]$Port = "3306"
)

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   NETTOYAGE DE LA BASE DE DONNÉES" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Vérifier que MySQL est installé
$mysqlPath = "mysql"
if (-not (Get-Command "mysql" -ErrorAction SilentlyContinue)) {
    Write-Host "❌ Erreur: MySQL n'est pas trouvé dans le PATH." -ForegroundColor Red
    Write-Host "💡 Assurez-vous que MySQL est installé et accessible." -ForegroundColor Yellow
    Write-Host "   Vous pouvez aussi spécifier le chemin complet, par exemple:" -ForegroundColor Yellow
    Write-Host '   $mysqlPath = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"' -ForegroundColor Yellow
    exit 1
}

Write-Host "📊 Paramètres de connexion:" -ForegroundColor Green
Write-Host "   Hôte: $Host" -ForegroundColor White
Write-Host "   Port: $Port" -ForegroundColor White
Write-Host "   Base de données: $Database" -ForegroundColor White
Write-Host "   Utilisateur: $User" -ForegroundColor White
Write-Host ""

# Demander confirmation
Write-Host "⚠️  ATTENTION: Cette opération va supprimer:" -ForegroundColor Yellow
Write-Host "   • Tous les clients (sauf l'admin)" -ForegroundColor Yellow
Write-Host "   • Tous leurs comptes" -ForegroundColor Yellow
Write-Host "   • Toutes leurs transactions" -ForegroundColor Yellow
Write-Host ""

$confirmation = Read-Host "Voulez-vous continuer? (oui/non)"
if ($confirmation -ne "oui") {
    Write-Host "❌ Opération annulée." -ForegroundColor Red
    exit 0
}

Write-Host ""
Write-Host "🔄 Nettoyage en cours..." -ForegroundColor Cyan
Write-Host ""

# Lire le fichier SQL
$sqlScriptPath = Join-Path $PSScriptRoot "src\main\resources\db\cleanup_test_data.sql"

if (-not (Test-Path $sqlScriptPath)) {
    Write-Host "❌ Erreur: Fichier SQL introuvable: $sqlScriptPath" -ForegroundColor Red
    exit 1
}

# Exécuter le script SQL
try {
    # Option 1: Avec mot de passe dans la ligne de commande (moins sécurisé mais plus simple)
    $env:MYSQL_PWD = $Password
    Get-Content $sqlScriptPath | & mysql -u $User -h $Host -P $Port $Database 2>&1 | ForEach-Object {
        if ($_ -match "ERROR") {
            Write-Host "❌ $_" -ForegroundColor Red
        } else {
            Write-Host "  $_" -ForegroundColor Gray
        }
    }
    Remove-Item Env:\MYSQL_PWD
    
    Write-Host ""
    Write-Host "✅ Nettoyage terminé avec succès!" -ForegroundColor Green
    Write-Host ""
    Write-Host "📋 Résumé:" -ForegroundColor Cyan
    Write-Host "   • Seul l'admin (tedkouevi601@gmail.com) reste dans la base" -ForegroundColor White
    Write-Host "   • Tous les autres clients ont été supprimés" -ForegroundColor White
    Write-Host "   • Les auto_increment ont été réinitialisés" -ForegroundColor White
    Write-Host ""
    
} catch {
    Write-Host "❌ Erreur lors de l'exécution du script SQL:" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
