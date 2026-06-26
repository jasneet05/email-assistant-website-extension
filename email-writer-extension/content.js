console.log("Email writer Extension - Content Script loaded");

function createAIButton() {
    const button = document.createElement('div');
    button.className = 'T-I J-J5-Ji aoO v7 T-I-atl L3';
    button.style.marginRight = '8px';
    button.style.marginLeft = '8px';
    button.innerHTML = 'AI Reply';
    button.setAttribute('role', 'button');
    button.setAttribute('data-tooltip', 'Generate AI Reply');
    return button;
}

function getEmailContent() {
    const selectors = [
        '.h7',
        '.a3s.aiL',
        '.gmail_quote',
        '[role="presentation"]'
    ];
    for (const selector of selectors) {
        const content = document.querySelector(selector);
        if (content) return content.innerText.trim();
    }
    return '';
}


function findComposeToolbar() {
    const selectors = [
        '.aDh', // Gmail compose toolbar
        '.btc', // Gmail reply toolbar
        '[role="dialog"]', // Gmail dialog toolbar
        '.gU.Up' // Gmail new compose toolbar
    ];
    for (const selector of selectors) {
        const toolbar = document.querySelector(selector);
        if (toolbar) return toolbar;
    }
    return null;
}

function injectButton() {
    const existingButton = document.querySelector('.ai-reply-button');
    if (existingButton) {
        existingButton.remove();
    }

    const button = createAIButton();
    button.classList.add('ai-reply-button');

    button.addEventListener('click', async () => {
        try {
            button.innerHTML = 'Generating...';
            button.disabled = true;

            const emailContent = getEmailContent();
            const response = await fetch('http://localhost:8080/api/email/generate', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    emailContent: emailContent,
                    tone: 'professional'
                })
            });

            if (!response.ok) {
                throw new Error('API Request Failed');
            }

            const generatedReply = await response.text();
            const composeBox = document.querySelector('[role="textbox"][g_editable="true"]');

            if (composeBox) {
                composeBox.focus();
                document.execCommand('insertText', false, generatedReply);
            } else {
                console.error("Compose box not found");
            }

        } catch (error) {
            console.error(error);
            alert('Failed to generate reply.');
        } finally {
            button.innerHTML = 'AI Reply';
            button.disabled = false;
        }
    });

    // Find the Send button to place the AI Reply button next to it
    const sendButton = document.querySelector('.aoO:not(.ai-reply-button)') ||
        document.querySelector('div[role="button"][data-tooltip*="Send"]') ||
        document.querySelector('div[role="button"][aria-label*="Send"]');

    if (sendButton) {
        console.log("Send button found, injecting AI button next to it");
        let insertTarget = sendButton;
        const parent = sendButton.parentElement;

        // If the Send button is wrapped in a split-button container (Send + Dropdown arrow),
        // we insert next to that container (parent) rather than inside it.
        if (parent && parent.children.length <= 3 && !parent.querySelector('.Aa')) {
            insertTarget = parent;
        }

        insertTarget.parentNode.insertBefore(button, insertTarget.nextSibling);
    } else {
        // Fallback to toolbar container if Send button is not found
        const toolbar = findComposeToolbar();
        if (toolbar) {
            console.log("Toolbar found as fallback, injecting AI button");
            toolbar.insertBefore(button, toolbar.firstChild);
        } else {
            console.log("Neither Send button nor Toolbar found");
        }
    }
}

const observer = new MutationObserver((mutations) => {
    for (const mutation of mutations) {
        const addedNodes = Array.from(mutation.addedNodes);
        const hasComposeElement = addedNodes.some(node => node.nodeType === Node.ELEMENT_NODE && (node.matches('.aDh, .btc, [role="dialog"]') || node.querySelector('.aDh, .btc, [role="dialog"]')));

        if (hasComposeElement) {
            console.log("Compose window detected");
            setTimeout(injectButton, 500);
        }
    }
});


observer.observe(document.body, { childList: true, subtree: true });