package br.com.cadeaagua.api.service;

import br.com.cadeaagua.api.entity.*;
import br.com.cadeaagua.api.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificacaoService {
    @Autowired
    private NotificacaoRepository notificacaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private final RestTemplate restTemplate = new RestTemplate();

    // n8n url
    private final String N8N_URL = "https://webhook.testesamas.me/webhook/cadeaAgua";

    public List<Notificacao> listarHistoricoPorUsuario(Integer usuarioId) {
        return notificacaoRepository.findHistoricoPorUsuario(usuarioId);
    }

    /**
     * Dispara alertas para todos os utilizadores vinculados ao bairro em rodízio.
     */
    public void processarAlertasDeRodizio(Cronograma cronograma) {
        String bairro = cronograma.getRegiao().getBairro();
        String statusCronograma = cronograma.getStatus_abastecimento();

        // 1. Busca os utilizadores filtrando pelo relacionamento com Endereço
        List<Usuario> moradores = usuarioRepository.findByEnderecoBairro(bairro);

        // 2. Persiste as notificações individualmente para o histórico e dispara o Webhook
        for (Usuario morador : moradores) {
            EmailStatusBairroTemplate.EmailStatusBairro email =
                    EmailStatusBairroTemplate.criar(morador, cronograma);

            // Salva na Base de Dados
            Notificacao notificacao = new Notificacao();
            notificacao.setTitulo("Alerta Cadê a Água?");
            notificacao.setMensagem(email.texto());
            notificacao.setData_envio(LocalDateTime.now());
            notificacao.setUsuario(morador);

            notificacaoRepository.save(notificacao);

            // n8n
            enviarParaN8n(morador, cronograma, email);
        }
    }

    private void enviarParaN8n(Usuario morador,
                               Cronograma cronograma,
                               EmailStatusBairroTemplate.EmailStatusBairro email) {
        try {
            // payload JSON
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("nome", morador.getNome());
            payload.put("email", morador.getEmail());
            payload.put("telefone", morador.getTelefone());
            payload.put("bairro", cronograma.getRegiao().getBairro());
            payload.put("status_abastecimento", cronograma.getStatus_abastecimento());
            payload.put("descricao", cronograma.getDescricao());
            payload.put("data_inicio", cronograma.getData_inicio());
            payload.put("data_fim", cronograma.getData_fim());
            payload.put("mensagem", email.texto());
            payload.put("html_email", email.html());

            // Headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(payload, headers);

            // POST
            restTemplate.postForEntity(N8N_URL, request, String.class);

            System.out.println("Webhook enviado ao n8n com sucesso para: " + morador.getNome());

        } catch (Exception e) {
            // n8n offline, avisa a gente
            System.err.println("Falha ao enviar webhook ao n8n para " + morador.getNome() + ": " + e.getMessage());
        }
    }
}
