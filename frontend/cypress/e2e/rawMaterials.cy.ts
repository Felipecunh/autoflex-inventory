describe('Raw Materials Page', () => {
  beforeEach(() => {
    cy.visit('/raw-materials');
  });

  it('should display the raw materials page', () => {
    cy.get('h2').should('contain', 'Raw Materials');
    cy.get('button').contains('+ New Material').should('be.visible');
  });

  it('should create a new raw material', () => {
    const ts = Date.now();
    cy.createRawMaterial(`RM-${ts}`, `Test Material ${ts}`, '250.5000');
    cy.contains('Raw material created successfully').should('be.visible');
    cy.get('table').should('contain', `RM-${ts}`);
    cy.get('table').should('contain', `Test Material ${ts}`);
  });

  it('should edit an existing raw material', () => {
    const ts = Date.now();
    cy.createRawMaterial(`RME-${ts}`, `To Edit ${ts}`, '100');
    cy.contains('Raw material created successfully').should('be.visible');

    cy.get('table tbody tr').contains(`RME-${ts}`).parent('tr')
      .find('button').contains('Edit').click();

    cy.get('#name').clear().type(`Edited Material ${ts}`);
    cy.get('#stockQuantity').clear().type('999');
    cy.get('button[type="submit"]').contains('Update').click();
    cy.contains('Raw material updated successfully').should('be.visible');
    cy.get('table').should('contain', `Edited Material ${ts}`);
  });

  it('should delete a raw material', () => {
    const ts = Date.now();
    cy.createRawMaterial(`RMD-${ts}`, `To Delete ${ts}`, '10');
    cy.contains('Raw material created successfully').should('be.visible');

    cy.get('table tbody tr').contains(`RMD-${ts}`).parent('tr')
      .find('button').contains('Delete').click();

    cy.contains('Raw material deleted successfully').should('be.visible');
    cy.get('table').should('not.contain', `RMD-${ts}`);
  });
});
