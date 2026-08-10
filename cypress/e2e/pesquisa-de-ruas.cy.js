describe('Teste de Interface - Pesquisa de Ruas', () => {

  it('Deve pesquisar uma rua e exibir os resultados corretamente', () => {

    cy.intercept(
        'GET',
        '**/api/localizacoes/logradouros/buscar*'
    ).as('buscarRua');

    cy.visit('http://localhost:8080/hero.html');

    cy.get('#streetSearchInput')
        .type('Rua Acre');

    cy.get('#streetSearchForm')
        .submit();

    cy.wait('@buscarRua')
        .its('response.statusCode')
        .should('eq', 200);

    // Verifica se existe pelo menos um resultado
    cy.get('#streetSearchResults .street-result')
        .should('have.length.greaterThan', 0);

    // Verifica se a rua pesquisada aparece
    cy.contains('Rua Acre')
        .should('be.visible');

    // Verifica se o status foi exibido
    cy.get('#streetSearchResults .street-status')
        .should('exist');

  });

});