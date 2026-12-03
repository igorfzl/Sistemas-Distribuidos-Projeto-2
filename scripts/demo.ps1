$ErrorActionPreference = "Stop"

$Loja = "http://localhost:8080"
$Gerenciador = "http://localhost:8088"
$Email = "http://localhost:8083"

function New-Compra {
    param(
        [string[]]$Produtos,
        [string]$ValorSimulado = ""
    )

    $form = @()
    foreach ($produto in $Produtos) {
        $form += @("--data-urlencode", "produtosIds=$produto")
    }
    $form += @(
        "--data-urlencode", "cep=69088-020",
        "--data-urlencode", "numeroEndereco=123",
        "--data-urlencode", "numeroCartao=4111111111111111",
        "--data-urlencode", "email=cliente@teste.com",
        "--data-urlencode", "valorSimulado=$ValorSimulado"
    )

    $location = & curl.exe -s -o NUL -w "%{redirect_url}" -X POST "$Loja/comprar" @form
    if ([string]::IsNullOrWhiteSpace($location)) {
        throw "A loja nao retornou o redirecionamento do pedido. Verifique os containers."
    }

    return ($location.Trim() -split "/")[-1]
}

function Wait-Compra {
    param([string]$Id, [int]$TimeoutSeconds = 30)

    $limite = (Get-Date).AddSeconds($TimeoutSeconds)
    $compra = $null

    do {
        $compra = Invoke-RestMethod "$Gerenciador/compras/$Id"
        if ($compra.status -ne "AGUARDANDO_PAGAMENTO") {
            return $compra
        }
        Start-Sleep -Milliseconds 1000
    } while ((Get-Date) -lt $limite)

    return $compra
}

Write-Host ""
Write-Host "=== CENARIO 1: compra aprovada ===" -ForegroundColor Cyan
$idSucesso = New-Compra -Produtos @("prod-001", "prod-002")
Write-Host "Pedido criado: $idSucesso"
$sucesso = Wait-Compra -Id $idSucesso
$emailsSucesso = Invoke-RestMethod "$Email/emails/$idSucesso"

Write-Host "Status......: $($sucesso.status)"
Write-Host "Nota fiscal.: $($sucesso.numeroNota)"
Write-Host "Rastreio....: $($sucesso.codigoRastreio)"
Write-Host "E-mails.....: $($emailsSucesso.Count)"
$emailsSucesso | ForEach-Object { Write-Host "  - [$($_.tipo)] $($_.assunto)" }

Write-Host ""
Write-Host "=== CENARIO 2: pagamento recusado (DLQ) ===" -ForegroundColor Yellow
$idFalha = New-Compra -Produtos @("prod-003") -ValorSimulado "-1,00"
Write-Host "Pedido criado: $idFalha"
$falha = Wait-Compra -Id $idFalha
$emailsFalha = Invoke-RestMethod "$Email/emails/$idFalha"

Write-Host "Status......: $($falha.status)"
Write-Host "Motivo......: $($falha.motivoFalha)"
Write-Host "E-mails.....: $($emailsFalha.Count)"
$emailsFalha | ForEach-Object { Write-Host "  - [$($_.tipo)] $($_.assunto)" }

Write-Host ""
if ($sucesso.status -ne "CONCLUIDA") {
    throw "Cenario 1 falhou: status esperado CONCLUIDA, obtido $($sucesso.status)."
}
if ($falha.status -ne "PAGAMENTO_FALHOU") {
    throw "Cenario 2 falhou: status esperado PAGAMENTO_FALHOU, obtido $($falha.status)."
}

Write-Host "OK: fluxo de sucesso e fluxo com DLQ validados." -ForegroundColor Green
