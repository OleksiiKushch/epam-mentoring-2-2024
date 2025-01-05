// TODO: Find a way to prevent exposing certain methods in the global scope.
//  Only the `dialogStack` constant and the `showErrorDialog` function should be shared.

const dialogStack = [];

function showErrorDialog(title, message) {
  const dialog = createErrorDialog(title, message);

  const MAX_VISIBLE_DIALOGS = 3;
  const visibleDialogCount = Math.min(dialogStack.length, MAX_VISIBLE_DIALOGS);
  adjustDialogOffsets(dialogStack, visibleDialogCount);

  document.body.appendChild(dialog);
  dialog.show();
}

function createErrorDialog(title, message) {
  const dialog = new Coral.Dialog().set({
    id: `validation-error-dialog-${dialogStack.length}`,
    variant: 'error',
    closable: 'on',
    header: {
      innerHTML: title,
    },
    content: {
      innerHTML: `<p>${message}</p>`,
    },
    footer: {
      innerHTML: '<button is="coral-button" variant="primary" coral-close>Close</button>',
    },
  });

  dialog.on('coral-overlay:close', () => {
    dialogStack.shift();
  });

  dialogStack.unshift(dialog);

  return dialog;
}

function adjustDialogOffsets(stack, count) {
  const TOP_OFFSET = 8;
  let topOffset = (count - 1) * TOP_OFFSET;
  let leftOffset = count - 1;

  for (let i = 0; i < count; i++) {
    stack[i].style.cssText = `top: ${topOffset}%; left: ${leftOffset}%;`;
    topOffset -= TOP_OFFSET;
    leftOffset--;
  }
}
