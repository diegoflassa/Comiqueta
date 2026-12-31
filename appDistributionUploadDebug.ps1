# appDistributionUploadDebug.ps1
# Builds the debug APK and uploads it to Firebase App Distribution.

Write-Host "Building debug APK..."
./gradlew :app:assembleDebug

if ($LASTEXITCODE -ne 0) {
    Write-Error "Debug build failed. Aborting App Distribution upload."
    exit 1
}

Write-Host "Uploading debug APK to Firebase App Distribution..."
./gradlew :app:appDistributionUploadDebug

if ($LASTEXITCODE -ne 0) {
    Write-Error "App Distribution upload for debug failed."
    exit 1
}

Write-Host "Debug APK successfully uploaded to Firebase App Distribution."
