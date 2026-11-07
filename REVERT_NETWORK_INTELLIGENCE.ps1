# REVERT_NETWORK_INTELLIGENCE.ps1
# One-click rollback script to return to the pre-development baseline branch (main)

Write-Host "Checking git status..." -ForegroundColor Cyan
$status = git status --porcelain
if ($status) {
    Write-Host "Warning: You have uncommitted changes in your working tree." -ForegroundColor Yellow
    $response = Read-Host "Do you want to stash your changes before reverting? (y/n)"
    if ($response -eq 'y') {
        git stash save "Backup before reverting feature/network-intelligence"
        Write-Host "Changes stashed successfully." -ForegroundColor Green
    } else {
        Write-Host "Aborting revert to prevent data loss." -ForegroundColor Red
        exit
    }
}

Write-Host "Switching back to main branch..." -ForegroundColor Cyan
git checkout main
if ($LASTEXITCODE -eq 0) {
    Write-Host "Successfully reverted to baseline branch 'main'." -ForegroundColor Green
    Write-Host "Your feature/network-intelligence branch is preserved safely." -ForegroundColor Green
} else {
    Write-Host "Error: Failed to switch to main branch." -ForegroundColor Red
}
