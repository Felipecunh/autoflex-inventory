describe('Products Page', () => {
  beforeEach(() => {
    cy.visit('/products');
  });

  it('should display the products page', () => {
    cy.get('h2').should('contain', 'Products');
    cy.get('button').contains('+ New Product').should('be.visible');
  });

  it('should create a new product', () => {
    const ts = Date.now();
    cy.createProduct(`PROD-${ts}`, `Test Product ${ts}`, '150.00');
    cy.contains('Product created successfully').should('be.visible');
    cy.get('table').should('contain', `PROD-${ts}`);
    cy.get('table').should('contain', `Test Product ${ts}`);
  });

  it('should edit an existing product', () => {
    const ts = Date.now();
    cy.createProduct(`EDIT-${ts}`, `To Edit ${ts}`, '100.00');
    cy.contains('Product created successfully').should('be.visible');

    cy.get('table tbody tr').contains(`EDIT-${ts}`).parent('tr')
      .find('button').contains('Edit').click();

    cy.get('#name').clear().type(`Edited Product ${ts}`);
    cy.get('#value').clear().type('250.00');
    cy.get('button[type="submit"]').contains('Update').click();
    cy.contains('Product updated successfully').should('be.visible');
    cy.get('table').should('contain', `Edited Product ${ts}`);
  });

  it('should delete a product', () => {
    const ts = Date.now();
    cy.createProduct(`DEL-${ts}`, `To Delete ${ts}`, '50.00');
    cy.contains('Product created successfully').should('be.visible');

    cy.get('table tbody tr').contains(`DEL-${ts}`).parent('tr')
      .find('button').contains('Delete').click();

    cy.contains('Product deleted successfully').should('be.visible');
    cy.get('table').should('not.contain', `DEL-${ts}`);
  });

  it('should manage raw material associations', () => {
    const ts = Date.now();

    // Create a raw material first
    cy.visit('/raw-materials');
    cy.createRawMaterial(`RM-A-${ts}`, `Assoc Material ${ts}`, '500');
    cy.contains('Raw material created successfully').should('be.visible');

    // Create a product
    cy.visit('/products');
    cy.createProduct(`ASSOC-${ts}`, `Assoc Product ${ts}`, '300.00');
    cy.contains('Product created successfully').should('be.visible');

    // Open materials panel
    cy.get('table tbody tr').contains(`ASSOC-${ts}`).parent('tr')
      .find('button').contains('Materials').click();

    // Add a raw material
    cy.get('#rawMaterial').select(new RegExp(`Assoc Material ${ts}`));
    cy.get('#reqQty').clear().type('10');
    cy.get('button[type="submit"]').contains('Add').click();
    cy.contains('Raw material added to product').should('be.visible');

    // Verify it appears in the association table
    cy.get('.mt-4 table').should('contain', `Assoc Material ${ts}`);

    // Remove it
    cy.get('.mt-4 table tbody tr').contains(`Assoc Material ${ts}`).parent('tr')
      .find('button').contains('Remove').click();
    cy.contains('Raw material removed from product').should('be.visible');
  });
});
