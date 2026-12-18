param(
    [string]$OutDir = "C:\Users\1\Documents\Goety-Revelation\_compare\verify_20261113\interception"
)

Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

$clickFile = Join-Path $OutDir "_clicktest_result.txt"
$posFile = Join-Path $OutDir "_clicktest_pos.txt"
Remove-Item $clickFile -ErrorAction SilentlyContinue

$form = New-Object System.Windows.Forms.Form
$form.Text = "INCEP CLICK TEST"
$form.StartPosition = "Manual"
$form.Location = New-Object System.Drawing.Point(300, 300)
$form.Size = New-Object System.Drawing.Size(420, 320)
$form.TopMost = $true

$button = New-Object System.Windows.Forms.Button
$button.Text = "CLICK ME"
$button.Location = New-Object System.Drawing.Point(110, 110)
$button.Size = New-Object System.Drawing.Size(200, 90)
$button.Add_Click({
    ("CLICKED " + (Get-Date -Format "yyyy-MM-dd HH:mm:ss.fff")) | Add-Content -Path $clickFile -Encoding UTF8
})
$form.Controls.Add($button)

$form.Add_Shown({
    $c = $button.PointToScreen((New-Object System.Drawing.Point([int]($button.Width / 2), [int]($button.Height / 2))))
    ("{0},{1}" -f $c.X, $c.Y) | Set-Content -Path $posFile -Encoding UTF8
})

[System.Windows.Forms.Application]::Run($form)
