package br.com.cadeaagua.api.service;

import br.com.cadeaagua.api.entity.Cronograma;
import br.com.cadeaagua.api.entity.Usuario;

import java.text.Normalizer;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class EmailStatusBairroTemplate {
    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private EmailStatusBairroTemplate() {
    }

    public static EmailStatusBairro criar(Usuario morador, Cronograma cronograma) {
        String nome = textoOuPadrao(morador.getNome(), "morador(a)");
        String bairro = textoOuPadrao(cronograma.getRegiao().getBairro(), "seu bairro");
        String status = textoOuPadrao(cronograma.getStatus_abastecimento(), "Atualização disponível");
        String descricao = textoOuPadrao(
                cronograma.getDescricao(),
                "Acompanhe o cronograma e organize o consumo de água durante este período."
        );
        String inicio = cronograma.getData_inicio().format(DATA_BR);
        String fim = cronograma.getData_fim().format(DATA_BR);
        TemaStatus tema = temaDoStatus(status);

        String texto = """
                Olá, %s.

                O abastecimento em %s recebeu uma atualização.
                Status atual: %s
                Cronograma atual: de %s até %s.
                Detalhes: %s

                Este é um aviso automático do Cadê a Água?.
                """.formatted(nome, bairro, status, inicio, fim, descricao);

        String html = """
                <!doctype html>
                <html lang="pt-BR">
                  <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Atualização de abastecimento</title>
                  </head>
                  <body style="margin:0;padding:0;background-color:#eef8f9;color:#102531;font-family:Arial,Helvetica,sans-serif;">
                    <div style="display:none;max-height:0;overflow:hidden;opacity:0;color:transparent;">
                      O abastecimento no bairro %s mudou para %s. Confira o cronograma atual.
                    </div>
                    <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0" style="width:100%%;background-color:#eef8f9;">
                      <tr>
                        <td align="center" style="padding:28px 14px;">
                          <table role="presentation" width="640" cellspacing="0" cellpadding="0" border="0" style="width:100%%;max-width:640px;border:1px solid #dcebed;border-radius:24px;background-color:#ffffff;">
                            <tr>
                              <td style="padding:28px 40px;background-color:#123c4a;border-radius:24px 24px 0 0;">
                                <p style="margin:0;color:#9bd8c2;font-size:11px;font-weight:700;letter-spacing:1.4px;">CADÊ A ÁGUA?</p>
                                <p style="margin:7px 0 0;color:#ffffff;font-size:22px;font-weight:700;line-height:28px;">Atualização do seu bairro</p>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:36px 40px 24px;">
                                <p style="margin:0 0 10px;color:#65757d;font-size:15px;line-height:23px;">Olá, %s.</p>
                                <h1 style="margin:0;color:#102531;font-size:28px;line-height:36px;">O abastecimento em %s recebeu uma atualização.</h1>
                                <p style="margin:16px 0 0;color:#52656d;font-size:15px;line-height:24px;">Confira a situação atual e o período informado para se organizar com tranquilidade.</p>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:0 40px 18px;">
                                <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0" style="width:100%%;border:1px solid %s;border-radius:18px;background-color:%s;">
                                  <tr>
                                    <td style="padding:20px 22px;">
                                      <p style="margin:0 0 8px;color:%s;font-size:11px;font-weight:700;letter-spacing:1.2px;">%s</p>
                                      <p style="margin:0;color:%s;font-size:24px;font-weight:700;line-height:30px;">%s</p>
                                      <p style="margin:8px 0 0;color:#52656d;font-size:14px;line-height:21px;">Bairro %s</p>
                                    </td>
                                  </tr>
                                </table>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:0 40px 18px;">
                                <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0" style="width:100%%;border:1px solid #e3edef;border-radius:18px;">
                                  <tr>
                                    <td colspan="2" style="padding:20px 22px 14px;">
                                      <p style="margin:0;color:#0f6b78;font-size:11px;font-weight:700;letter-spacing:1.2px;">CRONOGRAMA ATUAL</p>
                                    </td>
                                  </tr>
                                  <tr>
                                    <td width="50%%" style="padding:0 12px 20px 22px;">
                                      <p style="margin:0 0 5px;color:#65757d;font-size:12px;">Início</p>
                                      <p style="margin:0;color:#102531;font-size:17px;font-weight:700;">%s</p>
                                    </td>
                                    <td width="50%%" style="padding:0 22px 20px 12px;">
                                      <p style="margin:0 0 5px;color:#65757d;font-size:12px;">Fim previsto</p>
                                      <p style="margin:0;color:#102531;font-size:17px;font-weight:700;">%s</p>
                                    </td>
                                  </tr>
                                </table>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:0 40px 28px;">
                                <table role="presentation" width="100%%" cellspacing="0" cellpadding="0" border="0" style="width:100%%;border-left:4px solid #38b6c5;background-color:#f7fbfb;">
                                  <tr>
                                    <td style="padding:16px 18px;">
                                      <p style="margin:0 0 6px;color:#0f6b78;font-size:12px;font-weight:700;">DETALHES DO AVISO</p>
                                      <p style="margin:0;color:#52656d;font-size:14px;line-height:22px;">%s</p>
                                    </td>
                                  </tr>
                                </table>
                              </td>
                            </tr>
                            <tr>
                              <td style="padding:20px 40px 26px;border-top:1px solid #e3edef;background-color:#f8fbfb;border-radius:0 0 24px 24px;">
                                <p style="margin:0;color:#65757d;font-size:12px;line-height:19px;">Você recebeu este email porque cadastrou um endereço no bairro %s. Este é um aviso automático do Cadê a Água?</p>
                              </td>
                            </tr>
                          </table>
                        </td>
                      </tr>
                    </table>
                  </body>
                </html>
                """.formatted(
                escapeHtml(bairro),
                escapeHtml(status),
                escapeHtml(nome),
                escapeHtml(bairro),
                tema.borda(),
                tema.fundo(),
                tema.destaque(),
                tema.rotulo(),
                tema.destaque(),
                escapeHtml(status),
                escapeHtml(bairro),
                inicio,
                fim,
                escapeHtml(descricao),
                escapeHtml(bairro)
        );

        return new EmailStatusBairro(texto, html);
    }

    private static TemaStatus temaDoStatus(String status) {
        String statusNormalizado = Normalizer.normalize(status, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);

        if (statusNormalizado.contains("manutencao") || statusNormalizado.contains("intermitente")) {
            return new TemaStatus("#8a5a0a", "#fff7dd", "#f1cd74", "ATENÇÃO AO ABASTECIMENTO");
        }

        return new TemaStatus("#a13e2d", "#fff0ec", "#f6b8a8", "ALERTA DE ABASTECIMENTO");
    }

    private static String textoOuPadrao(String valor, String padrao) {
        return valor == null || valor.isBlank() ? padrao : valor.trim();
    }

    private static String escapeHtml(String valor) {
        return valor
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#039;");
    }

    public record EmailStatusBairro(String texto, String html) {
    }

    private record TemaStatus(String destaque, String fundo, String borda, String rotulo) {
    }
}
