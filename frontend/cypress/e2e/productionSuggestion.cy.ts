describe('Production Suggestion Page', () => {
  beforeEach(() => {
    cy.visit('/production');
  });

  it('should display the production suggestion page', () => {
    cy.get('h2').should('contain', 'Production Suggestion');
    cy.get('button').contains(/Recalculate|Calculating/).should('be.visible');
  });

  it('should show summary card with totals', () => {
    cy.get('.summary-card', { timeout: 10000 }).should('be.visible');
    cy.get('.summary-label').should('contain', 'Products to Produce');
    cy.get('.summary-label').should('contain', 'Total Units');
    cy.get('.summary-label').should('contain', 'Total Estimated Value');
  });

  it('should display production items or empty state', () => {
    // Wait for loading to finish
    cy.get('.loading').should('not.exist', { timeout: 10000 });

    cy.get('body').then(($body) => {
      if ($body.find('.production-card').length > 0) {
        // Items exist — verify structure
        cy.get('.production-card').first().within(() => {
          cy.get('.production-rank').should('contain', '#1');
          cy.get('.production-info h3').should('not.be.empty');
          cy.get('.production-unit-value').should('contain', 'Unit value');
          cy.get('.qty-number').invoke('text').should('match', /\d+/);
          cy.get('.qty-label').should('contain', 'units');
          cy.get('.production-subtotal').should('not.be.empty');
        });

        // Verify material usage table exists
        cy.get('.production-card').first().find('.material-usage table').should('exist');
        cy.get('.production-card').first().find('.material-usage th').should('contain', 'Raw Material');
      } else {
        // Empty state
        cy.get('.empty-state').should('contain', 'No production possible');
      }
    });
  });

  it('should recalculate on button click', () => {
    cy.get('.summary-card', { timeout: 10000 }).should('be.visible');
    cy.get('button').contains('Recalculate').click();
    // Should show loading or recalculate
    cy.get('.summary-card', { timeout: 10000 }).should('be.visible');
  });

  it('should show total estimated value with currency format', () => {
    cy.get('.summary-card', { timeout: 10000 }).should('be.visible');
    cy.get('.summary-item.highlight .summary-value')
      .invoke('text')
      .should('match', /R\$\s*[\d,.]+/);
  });
});
