describe('Teste de Interface - Atualização de Perfil', () => {
  it('Deve fazer login, acessar o perfil, alterar o telefone e salvar', () => {
    // mapeia a chamada de login do Back-end
    cy.intercept('POST', '**/auth/login').as('requisicaoLogin');

    // passa na tela de login
    cy.visit('/login.html');

    // preenche o login com os dados
    cy.get('input[type="email"], input[placeholder*="gmail"]').type('rikecristian@gmail.com');
    cy.get('input[type="password"]').type('jonjonxxt1');

    // clica para logar
    cy.get('button').contains(/login/i).click();

    // aguarda confirmação do Back-end
    cy.wait('@requisicaoLogin').its('response.statusCode').should('eq', 200);

    // garante a navegação até o perfil
    cy.visit('/perfil.html');

    // seleciona o 4º input do formulário (Telefone), limpa e digita o novo número
    cy.get('input', { timeout: 10000 }).eq(4).clear().type('83999998888');

    // clica no botão "Salvar"
    cy.get('button').contains('Salvar').click();

    // valida a mensagem ou atualização na interface
    cy.get('input').eq(4).should('have.value', '83999998888');
  });
});