class CoralFieldsManager {

  #constants = EPAM.mentoring.events.constants.general;

  getFieldValue($field) {
    const foundationField = $field.adaptTo(this.#constants.FOUNDATION_FIELD);
    return foundationField.getValue();
  }

  setFieldValue($field, value) {
    const foundationField = $field.adaptTo(this.#constants.FOUNDATION_FIELD);
    foundationField.setValue(value);
  }

  validateField($field) {
    const fieldFoundationValidation = $field.adaptTo(this.#constants.FOUNDATION_VALIDATION);
    fieldFoundationValidation.checkValidity();
    fieldFoundationValidation.updateUI();
  }
}

createNamespace('EPAM.mentoring.events.dialog');

EPAM.mentoring.events.dialog.coralFieldsManager = new CoralFieldsManager();