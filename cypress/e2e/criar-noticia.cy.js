const API = 'http://localhost:8080';

// senha administrativa definida em application.properties (app.admin.secret)
const ADMIN_SECRET = 'cadeagua-admin-2026';

// ritmo da execução — aumente os valores para acompanhar o teste com mais calma
const PASSO = 1000;      // pausa em ms entre cada etapa
const DIGITACAO = 50;    // ms por caractere digitado

// conta administradora usada pelos testes
const ADMIN = {
  nome: 'Samuel Jorge',
  email: 'samuel.jorge1088@gmail.com',
  telefone: '83999990000',
  senha: 'admin123',
  endereco: {
    rua: 'Rua das Flores',
    bairro: 'Centro',
    cidade: 'Patos',
    cep: '58700-000'
  }
};

// pausa que só existe para deixar a execução visível
const pausa = () => cy.wait(PASSO, { log: false });

describe('Teste de Interface - Criação de Notícia pelo Admin', () => {
  const titulo = `Manutenção altera abastecimento no Centro [teste ${Date.now()}]`;
  let noticiaCriadaId = null;

  // garante que a conta administradora existe antes de rodar o teste.
  // se o e-mail já estiver no banco a API responde 400, o que também é aceitável.
  before(() => {
    cy.request({
      method: 'POST',
      url: `${API}/auth/register-admin`,
      body: { usuario: ADMIN, senhaAdministrador: ADMIN_SECRET },
      failOnStatusCode: false
    }).then(({ status, body }) => {
      expect(status, `register-admin respondeu: ${JSON.stringify(body)}`).to.be.oneOf([200, 400]);

      if (status === 400) {
        expect(body, 'a conta já deve existir no banco').to.contain('já cadastrado');
      }
    });
  });

  it('Deve logar como admin, acessar o painel e publicar uma notícia', () => {
    // mapeia as chamadas do Back-end
    cy.intercept('POST', '**/auth/login').as('requisicaoLogin');
    cy.intercept('POST', '**/api/noticias').as('criarNoticia');

    // passa na tela de login
    cy.visit('/login.html');
    pausa();

    // preenche o login com os dados da conta administradora
    cy.get('#email').type(ADMIN.email, { delay: DIGITACAO });
    pausa();

    cy.get('#senha').type(ADMIN.senha, { delay: DIGITACAO });
    pausa();

    // clica para logar
    cy.get('.btn-login').click();

    // aguarda confirmação do Back-end
    cy.wait('@requisicaoLogin').its('response.statusCode').should('eq', 200);

    // o próprio login.html redireciona para o painel quando o perfil é ADMIN
    cy.location('pathname').should('include', 'admin.html');
    cy.window()
      .its('localStorage')
      .invoke('getItem', 'usuarioPerfil')
      .should('eq', 'ADMIN');
    pausa();

    // rola até o formulário de notícia para acompanhar o preenchimento
    cy.get('#nova-noticia').scrollIntoView();
    pausa();

    // preenche o formulário de nova notícia
    cy.get('#newsForm').within(() => {
      cy.get('#titulo').clear().type(titulo, { delay: DIGITACAO });
      pausa();

      cy.get('#descricao').clear().type('Resumo curto da manutenção no Centro.', { delay: DIGITACAO });
      pausa();

      cy.get('#conteudo').clear().type('Conteúdo completo criado pelo teste automatizado.', { delay: DIGITACAO });
      pausa();

      cy.get('#imagem_url').clear().type('/assets/noticia-01.png', { delay: DIGITACAO });
      pausa();

      // #data_publicacao já vem preenchido com a data de hoje pelo próprio admin.html

      cy.get('button[type="submit"]').click();
    });

    // valida a resposta do Back-end e guarda o id para a limpeza
    cy.wait('@criarNoticia').then(({ response }) => {
      expect(response.statusCode).to.eq(200);
      expect(response.body.titulo).to.eq(titulo);
      noticiaCriadaId = response.body.id_notica;
    });

    // valida a mensagem de sucesso na interface
    cy.get('#formFeedback')
      .should('have.class', 'success')
      .and('contain', 'Notícia publicada com sucesso');
    pausa();

    // o formulário é limpo após a publicação
    cy.get('#titulo').should('have.value', '');

    // valida que a notícia passou a aparecer na listagem do painel
    cy.contains('h3', titulo, { timeout: 10000 })
      .should('exist')
      .scrollIntoView();

    // pausa final só para dar tempo de ver o resultado na tela
    pausa();
    pausa();
  });

  // remove a notícia criada para o teste poder rodar novamente sem sujar o banco
  after(() => {
    if (noticiaCriadaId) {
      cy.request('DELETE', `${API}/api/noticias/${noticiaCriadaId}`);
    }
  });
});
