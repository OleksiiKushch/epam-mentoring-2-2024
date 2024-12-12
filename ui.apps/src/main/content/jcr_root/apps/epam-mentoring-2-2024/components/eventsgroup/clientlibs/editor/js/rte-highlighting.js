$(document).on('foundation-contentloaded', (event) => {
  const $target = $(event.target);
  $target.find('.cq-RichText\x3e.cq-RichText-editable').each(function () {
    const currentElement = this;

    $(this).on('click', function (event) {
      event.stopPropagation();
      currentElement.classList.add('is-not-highlighted');
    });

    $(document).on('click', function () {
      currentElement.classList.remove('is-not-highlighted');
    });
  });
});
