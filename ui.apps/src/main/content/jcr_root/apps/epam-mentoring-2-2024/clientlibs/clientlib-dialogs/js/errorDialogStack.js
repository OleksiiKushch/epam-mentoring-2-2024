class ErrorDialogManager {
  dialogStack = [];

  showErrorDialog(title, message) {
    const dialog = this.#createErrorDialog(title, message);

    const MAX_VISIBLE_DIALOGS = 3;
    const visibleDialogCount = Math.min(this.dialogStack.length, MAX_VISIBLE_DIALOGS);
    this.#adjustDialogOffsets(this.dialogStack, visibleDialogCount);

    document.body.appendChild(dialog);
    dialog.show();
  }

  #createErrorDialog(title, message) {
    const dialog = new Coral.Dialog().set({
      id: `validation-error-dialog-${this.dialogStack.length}`,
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
      this.dialogStack.shift();
    });

    this.dialogStack.unshift(dialog);

    return dialog;
  }

  #adjustDialogOffsets(stack, count) {
    const TOP_OFFSET = 8;
    let topOffset = (count - 1) * TOP_OFFSET;
    let leftOffset = count - 1;

    for (let i = 0; i < count; i++) {
      stack[i].style.cssText = `top: ${topOffset}%; left: ${leftOffset}%;`;
      topOffset -= TOP_OFFSET;
      leftOffset--;
    }
  }
}

createNamespace('EPAM.mentoring.events');

EPAM.mentoring.events.dialog = new ErrorDialogManager();
