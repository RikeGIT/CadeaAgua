# Integração com n8n e Resend - Projeto "Cadê a Água?"

## Funcionamento

Quando um cronograma com status diferente de `Normal` é registrado, a API:

1. identifica os moradores do bairro;
2. salva uma notificação no histórico de cada morador;
3. monta as versões em texto e HTML do email;
4. dispara um webhook para o n8n por morador.

O n8n precisa somente de dois nodes:

```text
Webhook -> HTTP Request
```

## Configuração do node HTTP Request

Configure o node que envia para o Resend:

- método: `POST`;
- URL: `https://api.resend.com/emails`;
- autenticação: header `Authorization` com o valor `Bearer SUA_CHAVE_RESEND`;
- header `Content-Type`: `application/json`;
- body content type: `JSON`.

No campo do corpo JSON, cole o conteúdo de
[`n8n/resend-http-request-body-expression.txt`](n8n/resend-http-request-body-expression.txt):

```javascript
{{ JSON.stringify({
  from: 'Cade a água? <contato@moisesramos.com.br>',
  to: [$json.body.email],
  subject: 'Atenção, o status da sua rua mudou',
  text: $json.body.mensagem,
  html: $json.body.html_email
}) }}
```

O formato mantém as expressões em `$json.body.*`, pois o node `Webhook` do n8n
armazena o JSON recebido dentro de `body`. O uso de `JSON.stringify(...)` é
necessário porque o HTML possui aspas e quebras de linha. Ele faz o escape desses
caracteres antes que o node `HTTP Request` valide o corpo JSON.

Como alternativa, selecione `Using Fields Below` no node `HTTP Request` e
cadastre os campos separadamente:

| Nome | Valor |
| --- | --- |
| `from` | `Cade a água? <contato@moisesramos.com.br>` |
| `to` | `{{ $json.body.email }}` |
| `subject` | `Atenção, o status da sua rua mudou` |
| `text` | `{{ $json.body.mensagem }}` |
| `html` | `{{ $json.body.html_email }}` |

## Payload enviado pela API

```json
{
  "nome": "Ana Silva",
  "email": "ana@example.com",
  "telefone": "83999999999",
  "bairro": "Centro",
  "status_abastecimento": "Manutenção",
  "descricao": "Manutenção emergencial na rede principal.",
  "data_inicio": "2026-06-02",
  "data_fim": "2026-06-03",
  "mensagem": "Versão em texto simples do aviso.",
  "html_email": "<!doctype html>..."
}
```

O `text` funciona como alternativa para clientes de email simples. O `html`
entrega o layout formatado com status atual, bairro, datas do cronograma e
detalhes do aviso.
