describe('Teste de Interface - Pesquisa de Ruas', () => {

  it('Deve pesquisar uma rua e exibir os resultados corretamente', () => {

    // Monitora a requisição de busca de ruas feita para a API
    cy.intercept(
        'GET',
        '**/api/localizacoes/logradouros/buscar*'
    ).as('buscarRua');

    // Acessa a página principal da aplicação
    cy.visit('http://localhost:8080/hero.html');

    // Digita o nome da rua que será pesquisada
    cy.get('#streetSearchInput')
        .type('Rua Acre');

    // Envia o formulário de pesquisa
    cy.get('#streetSearchForm')
        .submit();

    // Aguarda a resposta da API e verifica se retornou sucesso (200)
    cy.wait('@buscarRua')
        .its('response.statusCode')
        .should('eq', 200);

    // Verifica se pelo menos um resultado foi encontrado
    cy.get('#streetSearchResults .street-result')
        .should('have.length.greaterThan', 0);

    // Verifica se a rua pesquisada aparece na tela
    cy.contains('Rua Acre')
        .should('be.visible');

    // Verifica se o status de abastecimento foi exibido
    cy.get('#streetSearchResults .street-status')
        .should('exist');

  });

});
