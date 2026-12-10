# Arranca el backend de MiBolsillo pidiendo la clave de Gemini sin mostrarla en pantalla.
# Uso (desde esta carpeta):  & .\iniciar_backend.ps1
Set-Location $PSScriptRoot

$segura = Read-Host "Pega tu clave de Gemini (no se mostrará) y presiona Enter; déjala vacía para arrancar sin Bolsi" -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($segura)
$clave = [Runtime.InteropServices.Marshal]::PtrToStringAuto($bstr)
[Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
if ($clave) { $env:GEMINI_API_KEY = $clave.Trim() }

Write-Host "Backend en http://0.0.0.0:8000 (Ctrl+C para detenerlo)"
uvicorn app.main:app --host 0.0.0.0 --port 8000
