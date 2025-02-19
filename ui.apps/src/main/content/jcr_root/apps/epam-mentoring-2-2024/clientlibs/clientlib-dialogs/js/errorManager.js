class ErrorDialogStackManager {
  stack = [];

  showErrorDialog(title, message) {
    const dialog = this.#createErrorDialog(title, message);

    const MAX_VISIBLE_DIALOGS = 3;
    const visibleDialogCount = Math.min(this.stack.length, MAX_VISIBLE_DIALOGS);
    this.#adjustDialogOffsets(this.stack, visibleDialogCount);

    document.body.appendChild(dialog);
    dialog.show();
  }

  #createErrorDialog(title, message) {
    const dialog = new Coral.Dialog().set({
      id: `validation-error-dialog-${this.stack.length}`,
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
      this.stack.shift();
    });

    this.stack.unshift(dialog);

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

class ErrorHighlightManager {
  errorHighlightMultifieldItem(rootElementOfMultifieldItemFields, errorMessage) {
    const alertIcon = new Coral.Icon().set({
      icon: 'alert',
      size: 'S',
    });
    alertIcon.classList.add('coral-Form-fielderror');

    const tooltip = new Coral.Tooltip().set({
      content: {
        innerHTML: errorMessage,
      },
      variant: 'error',
      placement: 'bottom',
      target: alertIcon,
    });

    rootElementOfMultifieldItemFields.append(alertIcon);
    rootElementOfMultifieldItemFields.append(tooltip);
  }

  removeErrorHighlightingOfMultifieldItem(rootElementOfMultifieldItemFields) {
    $(rootElementOfMultifieldItemFields).children('coral-icon, coral-tooltip').remove();
  }

  errorHighlightDialogTab(tabName) {
    this.#switchErrorHighlightingOfDialogTab(tabName, true);
  }

  removeErrorHighlightingOfDialogTab(tabName) {
    this.#switchErrorHighlightingOfDialogTab(tabName, false);
  }

  #switchErrorHighlightingOfDialogTab(tabName, isHighlight) {
    $(document)
      .find('coral-dialog coral-tab')
      .get()
      .forEach((tab) => {
        const label = tab.querySelector('coral-tab-label');
        if (label && label.textContent.trim() === tabName) {
          if (isHighlight) {
            tab.classList.add('is-invalid');
            tab.setAttribute('aria-invalid', 'true');
            tab.setAttribute('invalid', '');
          } else {
            tab.classList.remove('is-invalid');
            tab.removeAttribute('aria-invalid');
            tab.removeAttribute('invalid');
          }

          const icon = tab.querySelector('coral-icon');
          if (icon) {
            if (isHighlight) {
              icon.removeAttribute('hidden');
            } else {
              icon.setAttribute('hidden', '');
            }
          }
        }
      });
  }
}

createNamespace('EPAM.mentoring.events.dialog');

EPAM.mentoring.events.dialog.error = {
  dialogStackManager: new ErrorDialogStackManager(),
  highlightManager: new ErrorHighlightManager(),
};
