(function () {
  const registry = $(window).adaptTo('foundation-registry');

  registry.register('foundation.validation.validator', {
    selector: '[data-validation=event-startDate-validation]',
    validate: function (element) {
      const el = $(element);

    }
  });
})();
