const uniqueId = () => Date.now().toString(36);

Cypress.Commands.add('createProduct', (code: string, name: string, value: string) => {
  cy.get('button').contains('+ New Product').click();
  cy.get('#code').clear().type(code);
  cy.get('#name').clear().type(name);
  cy.get('#value').clear().type(value);
  cy.get('button[type="submit"]').contains('Create').click();
});

Cypress.Commands.add('createRawMaterial', (code: string, name: string, stock: string) => {
  cy.get('button').contains('+ New Material').click();
  cy.get('#code').clear().type(code);
  cy.get('#name').clear().type(name);
  cy.get('#stockQuantity').clear().type(stock);
  cy.get('button[type="submit"]').contains('Create').click();
});

Cypress.Commands.add('uniqueId', () => {
  return cy.wrap(uniqueId());
});

declare global {
  namespace Cypress {
    interface Chainable {
      createProduct(code: string, name: string, value: string): Chainable<void>;
      createRawMaterial(code: string, name: string, stock: string): Chainable<void>;
      uniqueId(): Chainable<string>;
    }
  }
}

export {};
