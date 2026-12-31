# appDistributionUploadRelease.ps1
# Builds the release APK (minified, signed) and uploads it to Firebase App Distribution.
# Requires keystore.properties and a valid keystore.jks at the root.

Write-Host "Building release APK..."
./gradlew :app:assembleRelease

if ($LASTEXITCODE -ne 0) {
    Write-Error "Release build failed. Aborting App Distribution upload."
    exit 1
}

Write-Host "Uploading release APK to Firebase App Distribution..."
./gradlew :app:appDistributionUploadRelease

if ($LASTEXITCODE -ne 0) {
    Write-Error "App Distribution upload for release failed."
    exit 1
}

Write-Host "Release APK successfully uploaded to Firebase App Distribution."
