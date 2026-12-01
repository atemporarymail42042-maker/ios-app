package com.example.browser

object InstagramAutoSignupHelper {

    fun isInstagramUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase()
        return lower.contains("instagram.com")
    }

    fun buildToggleFlagScript(enabled: Boolean): String {
        return """
            (function() {
              try {
                window.__blastAutoSignupEnabled = $enabled;
                if ($enabled && typeof window.__blastRunAutoStep === 'function') {
                  window.__blastRunAutoStep();
                }
              } catch (_) {}
            })();
        """.trimIndent()
    }

    fun buildInstallScript(enabled: Boolean): String {
        return """
            (function() {
              try {
                window.__blastAutoSignupEnabled = $enabled;
                if (window.__blastIgAutoInstalled) {
                  if ($enabled && typeof window.__blastRunAutoStep === 'function') {
                    window.__blastRunAutoStep();
                  }
                  return;
                }
                window.__blastIgAutoInstalled = true;

                const BD_NAMES = [
                  "Tahmid Hasan", "Nusrat Jahan", "Tanvir Ahmed", "Farhana Akter",
                  "Rafiqul Islam", "Sadia Afrin", "Mehedi Hasan", "Tasnim Tabassum",
                  "Shakib Mahmud", "Mim Akter", "Rashedul Karim", "Sumaiya Rahman",
                  "Naimur Rahman", "Jannatul Ferdous", "Ariful Islam", "Mahmudul Hasan",
                  "Nadia Sultana", "Sabbir Hossain", "Lamia Islam", "Asifur Rahman",
                  "Fariha Tasnim", "Tariqul Islam", "Tanjila Khatun", "Kamrul Hasan",
                  "Sharmin Sultana", "Hasibul Islam", "Maliha Chowdhury", "Mushfiqur Rahman",
                  "Afia Anjum", "Shakil Ahmed", "Raisa Tabassum", "Imran Hossain",
                  "Nishat Tasnim", "Ashraful Alam", "Samira Khan", "Fahim Chowdhury",
                  "Tania Akter", "Rakibul Hasan", "Mehzabin Chowdhury", "Sohel Rana",
                  "Sabina Yasmin", "Jubayer Ahmed", "Nafisa Rahman", "Habibur Rahman",
                  "Ayesha Siddika", "Touhidul Islam", "Rima Akter", "Zahid Hasan",
                  "Monira Begum", "Saiful Islam", "Tahmina Akter", "Mahfuzur Rahman",
                  "Anika Tabassum", "Emon Hossain", "Puja Das", "Sajidul Haque",
                  "Rubaiya Islam", "Kawsar Ahmed", "Nabila Chowdhury", "Rezaul Karim"
                ];

                const GLOBAL_NAMES = [
                  "Ethan Miller", "Olivia Carter", "Liam Brooks", "Emma Collins",
                  "Noah Bennett", "Sophia Turner", "Lucas Hayes", "Ava Jenkins",
                  "Mason Foster", "Mia Reynolds", "Logan Cooper", "Amelia Parker",
                  "Caleb Morgan", "Harper Reed", "Owen Bailey", "Chloe Richardson",
                  "Dylan Howard", "Grace Peterson", "Nathan Price", "Lily Sanders",
                  "Ryan Mitchell", "Hannah Ross", "Julian Hughes", "Zoe Henderson",
                  "Isaac Ramirez", "Nora Coleman", "Leo Campbell", "Stella Flores",
                  "Adrian Morales", "Ruby Wallace", "Xavier Woods", "Clara Bryant",
                  "Gabriel Griffin", "Hazel Fisher", "Dominic Ortiz", "Elena Hayes",
                  "Julian Cruz", "Maya Chavez", "Sebastian Cook", "Aria Gomez",
                  "Connor Kelly", "Elena Murray", "Mateo Rivera", "Violet Diaz",
                  "Hunter Perry", "Audrey Long", "Christian Scott", "Savannah Green"
                ];

                function pickRandomBdName() {
                  let tz = '';
                  try {
                    tz = (Intl.DateTimeFormat().resolvedOptions().timeZone || '').toLowerCase();
                  } catch (_) {}
                  if (!tz || tz.includes('dhaka') || tz.includes('kolkata') || tz.includes('karachi')) {
                    return BD_NAMES[Math.floor(Math.random() * BD_NAMES.length)];
                  }
                  return GLOBAL_NAMES[Math.floor(Math.random() * GLOBAL_NAMES.length)];
                }

                function pickRandom6DigitPassword() {
                  const lower = 'abcdefghjkmnpqrstuvwxyz';
                  const upper = 'ABCDEFGHJKLMNPQRSTUVWXYZ';
                  const digits = '23456789';
                  const all = lower + upper + digits;
                  const len = 8 + Math.floor(Math.random() * 3);
                  const chars = [
                    upper[Math.floor(Math.random() * upper.length)],
                    lower[Math.floor(Math.random() * lower.length)],
                    digits[Math.floor(Math.random() * digits.length)]
                  ];
                  while (chars.length < len) {
                    chars.push(all[Math.floor(Math.random() * all.length)]);
                  }
                  for (let i = chars.length - 1; i > 0; i--) {
                    const j = Math.floor(Math.random() * (i + 1));
                    const tmp = chars[i];
                    chars[i] = chars[j];
                    chars[j] = tmp;
                  }
                  return chars.join('');
                }

                function pickRandomBirthday25To40() {
                  const now = new Date();
                  const minYear = now.getFullYear() - 38;
                  const maxYear = now.getFullYear() - 19;
                  const minDate = new Date(minYear, now.getMonth(), now.getDate() + 1);
                  const maxDate = new Date(maxYear, now.getMonth(), now.getDate());
                  const ts = minDate.getTime() + Math.random() * (maxDate.getTime() - minDate.getTime());
                  const d = new Date(ts);
                  const yyyy = d.getFullYear();
                  const mmNum = d.getMonth() + 1;
                  const ddNum = d.getDate();
                  const mm = String(mmNum).padStart(2, '0');
                  const dd = String(ddNum).padStart(2, '0');
                  return {
                    yyyy: yyyy,
                    mmNum: mmNum,
                    ddNum: ddNum,
                    mm: mm,
                    dd: dd,
                    iso: yyyy + '-' + mm + '-' + dd,
                    us: mm + '/' + dd + '/' + yyyy
                  };
                }

                function isHiddenByAncestor(el) {
                  let cur = el;
                  while (cur && cur !== document.body && cur !== document.documentElement) {
                    try {
                      if (cur.hasAttribute('hidden') || cur.hasAttribute('inert')) return true;
                      if (cur.getAttribute('aria-hidden') === 'true') return true;
                      const st = window.getComputedStyle(cur);
                      if (st.display === 'none' || st.visibility === 'hidden' || st.opacity === '0') {
                        return true;
                      }
                      if (st.overflow === 'hidden' || st.overflowX === 'hidden' || st.overflowY === 'hidden') {
                        const r = cur.getBoundingClientRect();
                        if (r && (r.width < 2 || r.height < 2)) return true;
                      }
                    } catch (_) {}
                    cur = cur.parentElement;
                  }
                  return false;
                }

                function isVisible(el) {
                  if (!el) return false;
                  try {
                    if (isHiddenByAncestor(el)) return false;
                    const rect = el.getBoundingClientRect();
                    if (!rect || rect.width < 4 || rect.height < 4) return false;
                    const vw = window.innerWidth || document.documentElement.clientWidth || 400;
                    if (rect.right <= 2 || rect.left >= vw - 2) return false;
                    return true;
                  } catch (_) {
                    return false;
                  }
                }

                function isElementPresent(el) {
                  if (!el) return false;
                  try {
                    if (el.closest('[aria-hidden="true"], [hidden], [inert]')) return false;
                    const style = window.getComputedStyle(el);
                    return style.display !== 'none' && style.visibility !== 'hidden';
                  } catch (_) {
                    return false;
                  }
                }

                function isDisabled(el) {
                  if (!el) return true;
                  try {
                    if (el.disabled === true || el.hasAttribute('disabled')) return true;
                    if (el.getAttribute('aria-disabled') === 'true') return true;
                    const disabledParent = el.closest('[aria-disabled="true"]');
                    if (disabledParent) return true;
                    const style = window.getComputedStyle(el);
                    if (style.pointerEvents === 'none') return true;
                  } catch (_) {}
                  return false;
                }

                function setReactValue(el, val) {
                  if (!el) return;
                  try {
                    try { el.focus({ preventScroll: true }); } catch (_) { try { el.focus(); } catch (__) {} }
                    const tag = (el.tagName || '').toUpperCase();
                    const proto = tag === 'SELECT'
                      ? HTMLSelectElement.prototype
                      : (tag === 'TEXTAREA' ? HTMLTextAreaElement.prototype : HTMLInputElement.prototype);
                    const desc = Object.getOwnPropertyDescriptor(proto, 'value');
                    if (el._valueTracker) {
                      el._valueTracker.setValue(val === '' ? '__blast_prev__' : '');
                    }
                    if (desc && desc.set) {
                      desc.set.call(el, val);
                    } else {
                      el.value = val;
                    }
                    try {
                      el.dispatchEvent(new InputEvent('input', {
                        bubbles: true,
                        cancelable: true,
                        composed: true,
                        inputType: val === '' ? 'deleteContentBackward' : 'insertText',
                        data: val === '' ? null : String(val)
                      }));
                    } catch (_) {
                      el.dispatchEvent(new Event('input', { bubbles: true, cancelable: true }));
                    }
                    el.dispatchEvent(new Event('change', { bubbles: true, cancelable: true }));
                    if (val && String(val).length > 0 && tag === 'INPUT') {
                      const lastCh = String(val).slice(-1);
                      try {
                        el.dispatchEvent(new KeyboardEvent('keyup', { key: lastCh, bubbles: true, cancelable: true }));
                      } catch (_) {}
                    }
                  } catch (_) {}
                }

                function normalizeText(str) {
                  return (str || '').replace(/\s+/g, ' ').trim().toLowerCase();
                }

                function getVisibleTextOfNode(el) {
                  if (!el) return '';
                  return normalizeText(el.innerText || el.textContent || el.getAttribute('aria-label') || el.value || '');
                }

                function findClickableByText(candidates) {
                  const targets = candidates.map(function(c) { return c.toLowerCase(); });
                  const allButtons = Array.from(document.querySelectorAll('button, [role="button"], a, [tabindex="0"], input[type="submit"], input[type="button"]'));
                  const matches = [];

                  for (let i = 0; i < allButtons.length; i++) {
                    const el = allButtons[i];
                    if (!isVisible(el)) continue;
                    const txt = getVisibleTextOfNode(el);
                    if (targets.indexOf(txt) !== -1) {
                      matches.push(el);
                    }
                  }

                  if (matches.length === 0) {
                    const textNodes = Array.from(document.querySelectorAll('span, div, p'));
                    for (let i = 0; i < textNodes.length; i++) {
                      const node = textNodes[i];
                      if (!isVisible(node)) continue;
                      const txt = normalizeText(node.innerText || node.textContent);
                      if (targets.indexOf(txt) !== -1) {
                        const clickable = node.closest('button, [role="button"], a, [tabindex="0"]');
                        if (clickable && isVisible(clickable)) {
                          matches.push(clickable);
                        } else {
                          const st = window.getComputedStyle(node);
                          if (st.cursor === 'pointer' && node.getBoundingClientRect().height >= 24) {
                            matches.push(node);
                          }
                        }
                      }
                    }
                  }

                  if (matches.length === 0) return null;

                  // Prefer an enabled button currently in the vertical viewport & top-most under elementFromPoint
                  const vh = window.innerHeight || document.documentElement.clientHeight || 800;
                  for (let i = matches.length - 1; i >= 0; i--) {
                    const btn = matches[i];
                    if (isDisabled(btn)) continue;
                    const r = btn.getBoundingClientRect();
                    if (r.top >= 0 && r.bottom <= vh) {
                      const cx = Math.round(r.left + r.width / 2);
                      const cy = Math.round(r.top + r.height / 2);
                      const hit = document.elementFromPoint(cx, cy);
                      if (hit && (btn === hit || btn.contains(hit) || hit.contains(btn))) {
                        return btn;
                      }
                    }
                  }
                  for (let i = matches.length - 1; i >= 0; i--) {
                    if (!isDisabled(matches[i])) return matches[i];
                  }
                  return matches[matches.length - 1];
                }

                function humanDelay(minMs, maxMs) {
                  return minMs + Math.floor(Math.random() * Math.max(1, maxMs - minMs + 1));
                }

                function performRealClick(el) {
                  if (!el) return false;
                  try {
                    const vh = window.innerHeight || document.documentElement.clientHeight || 800;
                    let rect = el.getBoundingClientRect();
                    if (rect.top < 0 || rect.bottom > vh) {
                      try { el.scrollIntoView({ block: 'center', inline: 'nearest' }); } catch (_) {}
                      rect = el.getBoundingClientRect();
                    }
                    const jitterX = Math.round((Math.random() - 0.5) * Math.min(12, Math.max(2, rect.width * 0.2)));
                    const jitterY = Math.round((Math.random() - 0.5) * Math.min(8, Math.max(2, rect.height * 0.2)));
                    const cx = Math.min(Math.round(rect.right - 2), Math.max(Math.round(rect.left + 2), Math.round(rect.left + rect.width / 2 + jitterX)));
                    const cy = Math.min(Math.round(rect.bottom - 2), Math.max(Math.round(rect.top + 2), Math.round(rect.top + rect.height / 2 + jitterY)));
                    const hit = document.elementFromPoint(cx, cy);
                    const target = (hit && (el === hit || el.contains(hit))) ? hit : el;

                    try { el.focus({ preventScroll: true }); } catch (_) {}

                    const commonOpts = {
                      bubbles: true,
                      cancelable: true,
                      view: window,
                      clientX: cx,
                      clientY: cy
                    };

                    try {
                      target.dispatchEvent(new PointerEvent('pointerdown', Object.assign({ pointerId: 1, pointerType: 'touch', isPrimary: true }, commonOpts)));
                    } catch (_) {}
                    try {
                      target.dispatchEvent(new MouseEvent('mousedown', commonOpts));
                    } catch (_) {}
                    try {
                      target.dispatchEvent(new PointerEvent('pointerup', Object.assign({ pointerId: 1, pointerType: 'touch', isPrimary: true }, commonOpts)));
                    } catch (_) {}
                    try {
                      target.dispatchEvent(new MouseEvent('mouseup', commonOpts));
                    } catch (_) {}

                    if (typeof target.click === 'function') {
                      target.click();
                    } else if (typeof el.click === 'function') {
                      el.click();
                    } else {
                      target.dispatchEvent(new MouseEvent('click', commonOpts));
                    }
                    return true;
                  } catch (_) {
                    try {
                      el.click();
                      return true;
                    } catch (__) {
                      return false;
                    }
                  }
                }

                let activeClickToken = 0;
                function clickWhenEnabled(btnTextCandidates, maxWaitMs, expectedScreenTerms, onDone) {
                  const myToken = ++activeClickToken;
                  const start = Date.now();
                  function attempt() {
                    if (!window.__blastAutoSignupEnabled || myToken !== activeClickToken) {
                      if (onDone) onDone(false);
                      return;
                    }
                    const curText = detectActiveScreenText();
                    if (curText && curText.indexOf('create a username') !== -1) {
                      if (onDone) onDone(false);
                      return;
                    }
                    if (expectedScreenTerms && expectedScreenTerms.length > 0) {
                      let screenMatches = false;
                      for (let i = 0; i < expectedScreenTerms.length; i++) {
                        if (curText.indexOf(expectedScreenTerms[i]) !== -1) {
                          screenMatches = true;
                          break;
                        }
                      }
                      if (!screenMatches) {
                        if (onDone) onDone(false);
                        return;
                      }
                    }
                    const btn = findClickableByText(btnTextCandidates);
                    if (btn && !isDisabled(btn)) {
                      if (performRealClick(btn)) {
                        if (onDone) onDone(true);
                        return;
                      }
                    }
                    if (Date.now() - start < maxWaitMs) {
                      setTimeout(attempt, 160);
                    } else if (onDone) {
                      onDone(false);
                    }
                  }
                  attempt();
                }

                function getVisibleInputs() {
                  return Array.from(document.querySelectorAll('input')).filter(function(el) {
                    return el.type !== 'hidden' && isVisible(el);
                  });
                }

                function findInputByHints(hints) {
                  const inputs = getVisibleInputs();
                  for (let i = 0; i < inputs.length; i++) {
                    const el = inputs[i];
                    const combined = (
                      (el.getAttribute('aria-label') || '') + ' ' +
                      (el.getAttribute('placeholder') || '') + ' ' +
                      (el.getAttribute('name') || '') + ' ' +
                      (el.getAttribute('autocomplete') || '') + ' ' +
                      (el.type || '')
                    ).toLowerCase();
                    for (let j = 0; j < hints.length; j++) {
                      if (combined.indexOf(hints[j]) !== -1) return el;
                    }
                  }
                  return inputs.length === 1 ? inputs[0] : (inputs[0] || null);
                }

                function detectActiveScreenText() {
                  const headings = Array.from(document.querySelectorAll('h1, h2, [role="heading"], span, div'));
                  const parts = [];
                  for (let i = 0; i < headings.length; i++) {
                    const el = headings[i];
                    if (el.children && el.children.length > 3) continue;
                    if (!isVisible(el)) continue;
                    const t = normalizeText(el.innerText || el.textContent);
                    if (t && t.length >= 8 && t.length <= 140) {
                      parts.push(t);
                    }
                  }
                  if (parts.length > 0) return parts.join(' | ');
                  return normalizeText(document.body ? document.body.innerText : '');
                }

                const stepCooldowns = {};
                function canRunStep(stepKey, cooldownMs) {
                  const now = Date.now();
                  if (stepCooldowns[stepKey] && (now - stepCooldowns[stepKey]) < cooldownMs) {
                    return false;
                  }
                  stepCooldowns[stepKey] = now;
                  return true;
                }

                function parseCssColor(cssColor) {
                  if (!cssColor || cssColor === 'none' || cssColor === 'transparent') return null;
                  const m = cssColor.match(/rgba?\(\s*(\d+(?:\.\d+)?)\s*[,\s]\s*(\d+(?:\.\d+)?)\s*[,\s]\s*(\d+(?:\.\d+)?)(?:\s*[,\/]\s*([0-9.]+%?))?/i);
                  if (m) {
                    if (m[4] !== undefined && parseFloat(m[4]) === 0) return null;
                    return [Math.round(parseFloat(m[1])), Math.round(parseFloat(m[2])), Math.round(parseFloat(m[3]))];
                  }
                  const hx6 = cssColor.trim().match(/^#([0-9a-f]{6})$/i);
                  if (hx6) {
                    const hex = hx6[1];
                    return [
                      parseInt(hex.slice(0, 2), 16),
                      parseInt(hex.slice(2, 4), 16),
                      parseInt(hex.slice(4, 6), 16)
                    ];
                  }
                  const hx3 = cssColor.trim().match(/^#([0-9a-f]{3})$/i);
                  if (hx3) {
                    const hex = hx3[1];
                    return [
                      parseInt(hex[0] + hex[0], 16),
                      parseInt(hex[1] + hex[1], 16),
                      parseInt(hex[2] + hex[2], 16)
                    ];
                  }
                  return null;
                }

                function isGreenColor(cssColor) {
                  const rgb = parseCssColor(cssColor);
                  if (!rgb) return false;
                  const r = rgb[0], g = rgb[1], b = rgb[2];
                  return g >= 75 && g > r + 15 && g > b + 10;
                }

                function isRedColor(cssColor) {
                  const rgb = parseCssColor(cssColor);
                  if (!rgb) return false;
                  const r = rgb[0], g = rgb[1], b = rgb[2];
                  return r >= 140 && r > g + 35 && r > b + 35;
                }

                function getFieldContainer(input) {
                  let best = input.parentElement || input;
                  let cur = input.parentElement;
                  for (let depth = 0; depth < 6 && cur && cur !== document.body; depth++) {
                    const hasNext = Array.from(cur.querySelectorAll('button, [role="button"]')).some(function(b) {
                      return normalizeText(b.innerText || b.textContent) === 'next';
                    });
                    if (hasNext) break;
                    best = cur;
                    cur = cur.parentElement;
                  }
                  return best;
                }

                function checkUsernameValidationState(input) {
                  if (!input) return 'loading';
                  if (input.getAttribute('aria-invalid') === 'true') return 'error';
                  const container = getFieldContainer(input);
                  if (!container) return 'loading';

                  const spinners = container.querySelectorAll('[role="progressbar"], [aria-busy="true"], [aria-label*="loading" i], [aria-label*="checking" i], [aria-label*="spinner" i]');
                  for (let i = 0; i < spinners.length; i++) {
                    if (isVisible(spinners[i])) return 'loading';
                  }

                  const containerText = normalizeText(container.innerText || '');
                  if (
                    containerText.indexOf("isn't available") !== -1 ||
                    containerText.indexOf('not available') !== -1 ||
                    containerText.indexOf('already') !== -1 ||
                    containerText.indexOf("can't use") !== -1 ||
                    containerText.indexOf('try another') !== -1 ||
                    containerText.indexOf('invalid') !== -1
                  ) {
                    return 'error';
                  }

                  const iconNodes = Array.from(container.querySelectorAll('svg, [role="img"], i, span, div, img'));
                  for (let i = 0; i < iconNodes.length; i++) {
                    const el = iconNodes[i];
                    if (el === input || !isVisible(el)) continue;

                    const label = normalizeText(
                      (el.getAttribute('aria-label') || '') + ' ' +
                      (el.getAttribute('title') || '') + ' ' +
                      (el.getAttribute('alt') || '')
                    );
                    if (label && (label.indexOf('loading') !== -1 || label.indexOf('checking') !== -1 || label.indexOf('spinner') !== -1)) {
                      return 'loading';
                    }
                    if (label && (label.indexOf('error') !== -1 || label.indexOf('invalid') !== -1 || label.indexOf('unavail') !== -1)) {
                      return 'error';
                    }
                    if (label && (label.indexOf('clear') !== -1 || label.indexOf('close') !== -1 || label.indexOf('delete') !== -1 || label.indexOf('remove') !== -1)) {
                      continue;
                    }
                    if (label && (label.indexOf('check') !== -1 || label.indexOf('valid') !== -1 || label.indexOf('avail') !== -1 || label.indexOf('tick') !== -1 || label.indexOf('success') !== -1 || label.indexOf('verified') !== -1 || label.indexOf('accept') !== -1)) {
                      return 'valid';
                    }

                    const tag = (el.tagName || '').toLowerCase();
                    if (tag === 'svg') {
                      const colorNodes = [el].concat(Array.from(el.querySelectorAll('path, circle, polyline, polygon, rect, line, g')));
                      if (el.parentElement) colorNodes.push(el.parentElement);
                      for (let j = 0; j < colorNodes.length; j++) {
                        const n = colorNodes[j];
                        try {
                          const attrFill = n.getAttribute && n.getAttribute('fill');
                          const attrStroke = n.getAttribute && n.getAttribute('stroke');
                          if (isGreenColor(attrFill) || isGreenColor(attrStroke)) return 'valid';
                          if (isRedColor(attrFill) || isRedColor(attrStroke)) return 'error';
                          const st = window.getComputedStyle(n);
                          if (isGreenColor(st.color) || isGreenColor(st.fill) || isGreenColor(st.stroke) || isGreenColor(st.backgroundColor)) {
                            return 'valid';
                          }
                          if (isRedColor(st.color) || isRedColor(st.fill) || isRedColor(st.stroke) || isRedColor(st.backgroundColor)) {
                            return 'error';
                          }
                        } catch (_) {}
                      }
                    } else {
                      try {
                        const rect = el.getBoundingClientRect();
                        if (rect.width <= 56 && rect.height <= 56) {
                          const st = window.getComputedStyle(el);
                          if (
                            isGreenColor(st.color) ||
                            isGreenColor(st.backgroundColor) ||
                            isGreenColor(st.borderColor) ||
                            isGreenColor(st.borderBottomColor)
                          ) {
                            return 'valid';
                          }
                          if (
                            isRedColor(st.color) ||
                            isRedColor(st.backgroundColor) ||
                            isRedColor(st.borderColor)
                          ) {
                            return 'error';
                          }
                        }
                      } catch (_) {}
                    }
                  }

                  return 'loading';
                }

                function readAutoBridgeState() {
                  try {
                    if (window.BlastAutoBridge && typeof window.BlastAutoBridge.getStateJson === 'function') {
                      const raw = window.BlastAutoBridge.getStateJson();
                      if (raw) return JSON.parse(raw);
                    }
                  } catch (_) {}
                  return { autoEnabled: false, phase: 'IDLE', igEmail: '', igUser: '', igOtp: '', igLastFilledOtp: '' };
                }

                function handleMobileScreen(pageText) {
                  if (pageText.indexOf("what's your mobile number") === -1 && pageText.indexOf("enter your mobile number") === -1) return false;
                  const signUpEmailBtn = findClickableByText(['sign up with email', 'sign up with email address']);
                  if (!signUpEmailBtn) return false;
                  if (canRunStep('mobile_to_email', 1200)) {
                    performRealClick(signUpEmailBtn);
                  }
                  return true;
                }

                function isCodeScreenText(pageText) {
                  if (!pageText) return false;
                  return pageText.indexOf('enter the confirmation code') !== -1 ||
                    pageText.indexOf('enter confirmation code') !== -1 ||
                    pageText.indexOf('enter the 6-digit code') !== -1 ||
                    pageText.indexOf('enter 6-digit code') !== -1 ||
                    (pageText.indexOf('confirmation code') !== -1 && (pageText.indexOf('email') !== -1 || pageText.indexOf('resend') !== -1));
                }

                function handleEmailScreen(pageText) {
                  if (pageText.indexOf("what's your email") === -1 && pageText.indexOf("enter your email") === -1) return false;
                  const bodyLower = normalizeText(document.body ? document.body.innerText : '');
                  if (/we restrict certain activity|protect our community|please wait a few minutes/i.test(bodyLower)) {
                    return true;
                  }
                  const input = findInputByHints(['email']);
                  if (!input) return true;
                  if (!input.__blastEmailHooked) {
                    input.__blastEmailHooked = true;
                    input.__blastPrevLen = (input.value || '').length;

                    input.__blastTriggerEmailNext = function() {
                      if (!window.__blastAutoSignupEnabled) return;
                      const val = (input.value || '').trim();
                      if (!val) return;
                      if (input.__blastLastEmailSubmitted === val) return;
                      input.__blastLastEmailSubmitted = val;
                      setTimeout(function() {
                        if (!window.__blastAutoSignupEnabled) return;
                        clickWhenEnabled(['next'], 4500, ["what's your email", 'enter your email']);
                      }, humanDelay(850, 1450));
                    };

                    input.addEventListener('paste', function() {
                      setTimeout(input.__blastTriggerEmailNext, 260);
                    });

                    input.addEventListener('input', function(e) {
                      const val = input.value || '';
                      const trimmed = val.trim();
                      const prevLen = input.__blastPrevLen || 0;
                      input.__blastPrevLen = val.length;
                      if (trimmed.length === 0) {
                        input.__blastLastEmailSubmitted = '';
                        return;
                      }
                      if (!window.__blastAutoSignupEnabled) return;
                      const isPasteType = e && (e.inputType === 'insertFromPaste' || e.inputType === 'insertReplacementText');
                      const looksLikeEmail = /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(trimmed);
                      const jumped = (val.length - prevLen) >= 3;
                      if (isPasteType || (looksLikeEmail && (jumped || prevLen === 0))) {
                        input.__blastTriggerEmailNext();
                      }
                    });
                  }

                  const bridge = readAutoBridgeState();
                  if (bridge.autoEnabled && bridge.igEmail && !input.__blastBridgeEmailApplied) {
                    const targetEmail = bridge.igEmail.trim();
                    if (targetEmail && (input.value || '').trim() !== targetEmail) {
                      input.__blastBridgeEmailApplied = true;
                      setReactValue(input, targetEmail);
                    }
                  }

                  const curEmail = (input.value || '').trim();
                  if (/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(curEmail) && input.__blastLastEmailSubmitted !== curEmail && canRunStep('email_fallback', 2000)) {
                    input.__blastTriggerEmailNext();
                  }
                  return true;
                }

                function readSplitCodeDigits(inputs) {
                  if (!inputs || inputs.length !== 6) return '';
                  return inputs.map(function(el) { return (el.value || '').replace(/\D/g, '').slice(0, 1); }).join('');
                }

                function fillSplitCodeInputs(inputs, code6) {
                  for (let i = 0; i < 6 && i < inputs.length; i++) {
                    const ch = code6.charAt(i);
                    if ((inputs[i].value || '') !== ch) {
                      setReactValue(inputs[i], ch);
                    }
                  }
                }

                function handleCodeScreen(pageText) {
                  if (!isCodeScreenText(pageText)) return false;
                  const visibleInputs = getVisibleInputs();
                  const isSplitSix = visibleInputs.length === 6 && visibleInputs.every(function(el) {
                    const ml = el.maxLength;
                    return ml === 1 || el.type === 'tel' || el.type === 'number' || el.type === 'text';
                  });
                  const input = isSplitSix ? visibleInputs[0] : findInputByHints(['confirmation', 'code', 'otp', 'tel', 'number', 'text']);
                  if (!input) return true;

                  const bodyLower = normalizeText(document.body ? document.body.innerText : '');
                  const hasInvalidCodeMsg = /confirmation code you entered is invalid|that code isn['’]?t valid|invalid or has expired/i.test(bodyLower);
                  const codeLock = window.__blastOtpSubmitLock || { email: '', otp: '', at: 0 };
                  const now = Date.now();

                  if (!input.__blastCodeHooked) {
                    input.__blastCodeHooked = true;

                    input.__blastCheckCodeAndSubmit = function(isUserEdit) {
                      if (!window.__blastAutoSignupEnabled) return;
                      const digits = isSplitSix
                        ? readSplitCodeDigits(visibleInputs)
                        : (input.value || '').replace(/\D/g, '');
                      if (digits.length < 6) {
                        input.__blastLastCodeSubmitted = '';
                        window.__blastInvalidOtpFirstSeenAt = 0;
                        return;
                      }
                      const code6 = digits.slice(0, 6);
                      const latestLock = window.__blastOtpSubmitLock || { email: '', otp: '', at: 0 };
                      if (input.__blastLastCodeSubmitted === code6) return;
                      if (!isUserEdit && latestLock.otp === code6 && (Date.now() - latestLock.at) < 20000) return;

                      // Do not click while a spinner/request is already in flight
                      const submitBtn = findClickableByText(['next', 'confirm', 'continue', 'submit']);
                      if (submitBtn && (submitBtn.getAttribute('aria-busy') === 'true' || submitBtn.querySelector('[role="progressbar"], [aria-busy="true"]'))) {
                        return;
                      }

                      input.__blastLastCodeSubmitted = code6;
                      window.__blastOtpSubmitLock = { email: (readAutoBridgeState().igEmail || ''), otp: code6, at: Date.now() };
                      try {
                        if (window.BlastAutoBridge && typeof window.BlastAutoBridge.markOtpFilled === 'function') {
                          window.BlastAutoBridge.markOtpFilled(code6);
                        }
                      } catch (_) {}
                      setTimeout(function() {
                        if (!window.__blastAutoSignupEnabled) return;
                        clickWhenEnabled(
                          ['next', 'confirm', 'continue', 'submit'],
                          5000,
                          ['enter the confirmation code', 'enter confirmation code', 'enter the 6-digit code', 'enter 6-digit code', 'confirmation code']
                        );
                      }, humanDelay(850, 1400));
                    };

                    const bindList = isSplitSix ? visibleInputs : [input];
                    bindList.forEach(function(el) {
                      el.addEventListener('paste', function(e) {
                        const isTrusted = !e || e.isTrusted !== false;
                        if (isTrusted) window.__blastInvalidOtpFirstSeenAt = 0;
                        setTimeout(function() { input.__blastCheckCodeAndSubmit(isTrusted); }, 250);
                      });
                      el.addEventListener('input', function(e) {
                        const isTrusted = !e || e.isTrusted === true;
                        if (isTrusted) window.__blastInvalidOtpFirstSeenAt = 0;
                        input.__blastCheckCodeAndSubmit(isTrusted);
                      });
                    });
                  }

                  const bridge = readAutoBridgeState();
                  if (bridge.autoEnabled && bridge.igEmail) {
                    const bridgeOtp = (bridge.igOtp || '').replace(/\D/g, '');
                    const alreadySubmittedThisBridgeOtp =
                      (bridge.igLastFilledOtp && bridge.igLastFilledOtp === bridgeOtp) ||
                      (codeLock.otp === bridgeOtp && codeLock.email === bridge.igEmail && (now - codeLock.at) < 25000);

                    if (bridgeOtp.length === 6) {
                      if (!alreadySubmittedThisBridgeOtp && !hasInvalidCodeMsg) {
                        const currentDigits = isSplitSix
                          ? readSplitCodeDigits(visibleInputs)
                          : (input.value || '').replace(/\D/g, '');
                        if (currentDigits !== bridgeOtp) {
                          if (isSplitSix) {
                            fillSplitCodeInputs(visibleInputs, bridgeOtp);
                          } else {
                            setReactValue(input, bridgeOtp);
                          }
                        }
                      }
                    } else if (bridge.phase === 'IG_SIGNUP' && window.__blastOtpRequestedKey !== bridge.igEmail) {
                      window.__blastOtpRequestedKey = bridge.igEmail;
                      try {
                        if (window.BlastAutoBridge && typeof window.BlastAutoBridge.requestOtp === 'function') {
                          window.BlastAutoBridge.requestOtp();
                        }
                      } catch (_) {}
                      return true;
                    }
                  }

                  const curDigits = isSplitSix
                    ? readSplitCodeDigits(visibleInputs)
                    : (input.value || '').replace(/\D/g, '');
                  if (
                    curDigits.length >= 6 &&
                    !hasInvalidCodeMsg &&
                    input.__blastLastCodeSubmitted !== curDigits.slice(0, 6) &&
                    !(codeLock.otp === curDigits.slice(0, 6) && (now - codeLock.at) < 20000)
                  ) {
                    input.__blastCheckCodeAndSubmit(false);
                  }
                  return true;
                }

                function handlePasswordScreen(pageText) {
                  if (pageText.indexOf('create a password') === -1) return false;
                  const input = findInputByHints(['password']);
                  if (!input) return true;
                  const val = (input.value || '').trim();
                  if ((!input.__blastPwdDone || val.length < 6) && canRunStep('password_fill', 2000)) {
                    input.__blastPwdDone = true;
                    stepCooldowns['password_next_retry'] = Date.now();
                    const pwd = pickRandom6DigitPassword();
                    setReactValue(input, pwd);
                    setTimeout(function() {
                      if (!window.__blastAutoSignupEnabled) return;
                      clickWhenEnabled(['next'], 4500, ['create a password']);
                    }, humanDelay(800, 1350));
                  } else if (input.__blastPwdDone && val.length >= 6 && canRunStep('password_next_retry', 3500)) {
                    clickWhenEnabled(['next'], 2500, ['create a password']);
                  }
                  return true;
                }

                function handleBirthdayScreen(pageText) {
                  if (pageText.indexOf("what's your birthday") === -1) return false;
                  if (window.__blastBdayDoneUrl === location.href && window.__blastBdayDoneAt && (Date.now() - window.__blastBdayDoneAt) < 15000) {
                    return true;
                  }
                  if (!canRunStep('birthday_fill', 2000)) return true;

                  const bday = pickRandomBirthday25To40();
                  let applied = false;

                  const dateInputs = Array.from(document.querySelectorAll('input[type="date"]'));
                  for (let i = 0; i < dateInputs.length; i++) {
                    const el = dateInputs[i];
                    if (isElementPresent(el)) {
                      setReactValue(el, bday.iso);
                      try { el.dispatchEvent(new Event('blur', { bubbles: true })); } catch (_) {}
                      applied = true;
                    }
                  }

                  if (!applied) {
                    const selects = Array.from(document.querySelectorAll('select')).filter(isVisible);
                    if (selects.length >= 3) {
                      selects.forEach(function(sel) {
                        const opts = Array.from(sel.options || []);
                        const hasYear = opts.some(function(o) { return /^(19\d\d|20\d\d)$/.test((o.value || o.text || '').trim()); });
                        const hasMonthName = opts.some(function(o) { return /january|february|jan|feb/i.test((o.text || '').trim()); });
                        if (hasYear) {
                          const targetOpt = opts.find(function(o) { return (o.value || '').trim() === String(bday.yyyy) || (o.text || '').trim() === String(bday.yyyy); });
                          if (targetOpt) setReactValue(sel, targetOpt.value);
                        } else if (hasMonthName || opts.length === 12 || (opts.length === 13 && !opts[0].value)) {
                          const targetOpt = opts.find(function(o) {
                            const v = (o.value || '').trim();
                            return v === String(bday.mmNum) || v === bday.mm || v === String(bday.mmNum - 1);
                          }) || opts[bday.mmNum - 1];
                          if (targetOpt) setReactValue(sel, targetOpt.value);
                        } else {
                          const targetOpt = opts.find(function(o) {
                            const v = (o.value || '').trim();
                            return v === String(bday.ddNum) || v === bday.dd;
                          });
                          if (targetOpt) setReactValue(sel, targetOpt.value);
                        }
                      });
                      applied = true;
                    }
                  }

                  if (!applied) {
                    const bInput = findInputByHints(['birthday', 'birth', 'date', 'mm/dd']);
                    if (bInput) {
                      setReactValue(bInput, bInput.type === 'date' ? bday.iso : bday.us);
                      applied = true;
                    }
                  }

                  if (applied) {
                    window.__blastBdayDoneUrl = location.href;
                    window.__blastBdayDoneAt = Date.now();
                    setTimeout(function() {
                      if (!window.__blastAutoSignupEnabled) return;
                      clickWhenEnabled(['next'], 4500, ["what's your birthday"]);
                    }, humanDelay(900, 1500));
                  }
                  return true;
                }

                function handleNameScreen(pageText) {
                  if (pageText.indexOf("what's your name") === -1) return false;
                  const input = findInputByHints(['full name', 'name']);
                  if (!input) return true;
                  const val = (input.value || '').trim();
                  if ((!input.__blastNameDone || val.length === 0) && canRunStep('name_fill', 2000)) {
                    input.__blastNameDone = true;
                    stepCooldowns['name_next_retry'] = Date.now();
                    const bdName = pickRandomBdName();
                    setReactValue(input, bdName);
                    setTimeout(function() {
                      if (!window.__blastAutoSignupEnabled) return;
                      clickWhenEnabled(['next'], 4500, ["what's your name"]);
                    }, humanDelay(800, 1350));
                  } else if (input.__blastNameDone && val.length > 0 && canRunStep('name_next_retry', 3500)) {
                    clickWhenEnabled(['next'], 2500, ["what's your name"]);
                  }
                  return true;
                }

                function handleUsernameScreen(pageText) {
                  if (pageText.indexOf('create a username') === -1) return false;
                  // Cancel any lingering pre-username Next click pollers immediately
                  activeClickToken++;

                  const input = findInputByHints(['username']);
                  if (!input) return true;

                  if (!input.__blastUsernameHooked) {
                    input.__blastUsernameHooked = true;
                    input.__blastUserRealInput = false;
                    input.__blastPrevLen = 0;

                    const isCurrentlyOnUsernameScreen = function() {
                      return detectActiveScreenText().indexOf('create a username') !== -1;
                    };

                    input.__blastStartUsernamePoll = function() {
                      if (!window.__blastAutoSignupEnabled) return;
                      if (!input.__blastUserRealInput) return;
                      if (!isCurrentlyOnUsernameScreen()) return;
                      const targetVal = (input.value || '').trim();
                      if (!targetVal) return;
                      if (input.__blastLastUserSubmitted === targetVal && input.__blastUsernamePollTimer) return;
                      if (input.__blastUsernamePollTimer) {
                        clearTimeout(input.__blastUsernamePollTimer);
                        input.__blastUsernamePollTimer = null;
                      }
                      const startedAt = Date.now();
                      let validFirstSeenAt = 0;

                      function pollCheckmark() {
                        if (!window.__blastAutoSignupEnabled || !input.__blastUserRealInput || !isCurrentlyOnUsernameScreen()) {
                          input.__blastUsernamePollTimer = null;
                          return;
                        }
                        if (!document.body || !document.body.contains(input)) {
                          input.__blastUsernamePollTimer = null;
                          return;
                        }
                        const currentVal = (input.value || '').trim();
                        if (!currentVal || currentVal !== targetVal) {
                          input.__blastUsernamePollTimer = null;
                          return;
                        }

                        const elapsed = Date.now() - startedAt;
                        const status = checkUsernameValidationState(input);
                        if (status === 'error') {
                          validFirstSeenAt = 0;
                          input.__blastLastUserSubmitted = '';
                          input.__blastUsernamePollTimer = null;
                          return;
                        }

                        if (status !== 'valid') {
                          validFirstSeenAt = 0;
                        } else if (elapsed >= 600 && validFirstSeenAt === 0) {
                          validFirstSeenAt = Date.now();
                        }

                        const nextBtn = findClickableByText(['next']);
                        const nextReady = nextBtn && !isDisabled(nextBtn);

                        if (
                          elapsed >= 600 &&
                          status === 'valid' &&
                          validFirstSeenAt > 0 &&
                          (Date.now() - validFirstSeenAt) >= 150 &&
                          nextReady
                        ) {
                          input.__blastLastUserSubmitted = currentVal;
                          input.__blastUsernamePollTimer = null;
                          performRealClick(nextBtn);
                          return;
                        }

                        if (elapsed < 25000) {
                          input.__blastUsernamePollTimer = setTimeout(pollCheckmark, 150);
                        } else {
                          input.__blastUsernamePollTimer = null;
                        }
                      }

                      input.__blastUsernamePollTimer = setTimeout(pollCheckmark, 450);
                    };

                    const scheduleFromUserInput = function() {
                      if (!window.__blastAutoSignupEnabled) return;
                      if (!input.__blastUserRealInput) return;
                      if (!isCurrentlyOnUsernameScreen()) return;
                      const val = (input.value || '').trim();
                      if (!val) {
                        input.__blastLastUserSubmitted = '';
                        if (input.__blastUsernamePollTimer) {
                          clearTimeout(input.__blastUsernamePollTimer);
                          input.__blastUsernamePollTimer = null;
                        }
                        return;
                      }
                      if (input.__blastDebounceTimer) {
                        clearTimeout(input.__blastDebounceTimer);
                      }
                      input.__blastDebounceTimer = setTimeout(function() {
                        if (!window.__blastAutoSignupEnabled || !input.__blastUserRealInput || !isCurrentlyOnUsernameScreen()) return;
                        const settled = (input.value || '').trim();
                        if (!settled) return;
                        if (input.__blastLastUserSubmitted === settled) return;
                        input.__blastStartUsernamePoll();
                      }, 320);
                    };

                    input.addEventListener('paste', function(e) {
                      if (e && e.isTrusted === false) return;
                      if (!isCurrentlyOnUsernameScreen()) return;
                      input.__blastUserRealInput = true;
                      input.__blastLastUserSubmitted = '';
                      setTimeout(scheduleFromUserInput, 120);
                    });

                    input.addEventListener('beforeinput', function(e) {
                      if (!e || e.isTrusted !== true) return;
                      if (!isCurrentlyOnUsernameScreen()) return;
                      if (e.inputType && e.inputType.indexOf('delete') !== -1) return;
                      input.__blastUserRealInput = true;
                    });

                    input.addEventListener('input', function(e) {
                      if (!e || e.isTrusted !== true) return;
                      if (!isCurrentlyOnUsernameScreen()) return;
                      const val = input.value || '';
                      const trimmed = val.trim();
                      input.__blastPrevLen = val.length;

                      if (trimmed.length === 0) {
                        input.__blastLastUserSubmitted = '';
                        if (input.__blastUsernamePollTimer) {
                          clearTimeout(input.__blastUsernamePollTimer);
                          input.__blastUsernamePollTimer = null;
                        }
                        return;
                      }
                      if (e.inputType && e.inputType.indexOf('delete') !== -1 && !input.__blastUserRealInput) {
                        return;
                      }
                      input.__blastUserRealInput = true;
                      if (!window.__blastAutoSignupEnabled) return;
                      input.__blastLastUserSubmitted = '';
                      scheduleFromUserInput();
                    });

                    input.addEventListener('compositionend', function(e) {
                      if (!e || e.isTrusted !== true) return;
                      if (!isCurrentlyOnUsernameScreen()) return;
                      if (!window.__blastAutoSignupEnabled) return;
                      if ((input.value || '').trim().length > 0) {
                        input.__blastUserRealInput = true;
                        input.__blastLastUserSubmitted = '';
                        scheduleFromUserInput();
                      }
                    });
                  }

                  const bridge = readAutoBridgeState();
                  if (bridge.autoEnabled && bridge.igUser) {
                    const targetUser = bridge.igUser.trim();
                    if (targetUser && !input.__blastBridgeUserApplied) {
                      input.__blastBridgeUserApplied = true;
                      input.__blastUserRealInput = true;
                      input.__blastLastUserSubmitted = '';
                      setReactValue(input, targetUser);
                      try { input.dispatchEvent(new Event('blur', { bubbles: true })); } catch (_) {}
                      if (typeof input.__blastStartUsernamePoll === 'function') {
                        input.__blastStartUsernamePoll();
                      }
                      return true;
                    }
                  }

                  // Until the user genuinely pastes/types, keep clearing any suggested random username Instagram inserts
                  if (!input.__blastUserRealInput) {
                    if ((input.value || '').length > 0) {
                      setReactValue(input, '');
                      try { input.focus(); } catch (_) {}
                    } else if (!input.__blastUsernameFocusedOnce) {
                      input.__blastUsernameFocusedOnce = true;
                      try { input.focus(); } catch (_) {}
                    }
                    if (!input.__blastFastClearTimer) {
                      let checks = 0;
                      const fastClear = function() {
                        input.__blastFastClearTimer = null;
                        if (!window.__blastAutoSignupEnabled || input.__blastUserRealInput) return;
                        if (!document.body || !document.body.contains(input)) return;
                        if (detectActiveScreenText().indexOf('create a username') === -1) return;
                        if ((input.value || '').length > 0) {
                          setReactValue(input, '');
                          try { input.focus(); } catch (_) {}
                        }
                        checks++;
                        if (checks < 25) {
                          input.__blastFastClearTimer = setTimeout(fastClear, 120);
                        }
                      };
                      input.__blastFastClearTimer = setTimeout(fastClear, 120);
                    }
                    return true;
                  }

                  return true;
                }

                function handleAgreeScreen(pageText) {
                  if (pageText.indexOf("agree to instagram") === -1 && pageText.indexOf('terms and policies') === -1) {
                    window.__blastAgreeFirstReadyAt = 0;
                    window.__blastAgreeLastRect = null;
                    return false;
                  }
                  if (pageText.indexOf('create a username') !== -1) {
                    window.__blastAgreeFirstReadyAt = 0;
                    window.__blastAgreeLastRect = null;
                    return false;
                  }

                  const now = Date.now();
                  if (window.__blastAgreeLastClickedAt && (now - window.__blastAgreeLastClickedAt) < 10000) {
                    return true;
                  }

                  const agreeBtn = findClickableByText(['i agree']);
                  if (!agreeBtn || isDisabled(agreeBtn)) {
                    window.__blastAgreeFirstReadyAt = 0;
                    window.__blastAgreeLastRect = null;
                    return true;
                  }

                  try {
                    if (
                      agreeBtn.getAttribute('aria-busy') === 'true' ||
                      agreeBtn.querySelector('[role="progressbar"], [aria-label*="loading" i], [aria-busy="true"]')
                    ) {
                      window.__blastAgreeFirstReadyAt = 0;
                      return true;
                    }
                  } catch (_) {}

                  const r = agreeBtn.getBoundingClientRect();
                  const vw = window.innerWidth || document.documentElement.clientWidth || 400;
                  const vh = window.innerHeight || document.documentElement.clientHeight || 800;
                  if (r.width < 50 || r.height < 24 || r.left < 2 || r.right > vw - 2 || r.top < 10 || r.bottom > vh - 4) {
                    window.__blastAgreeFirstReadyAt = 0;
                    window.__blastAgreeLastRect = null;
                    return true;
                  }

                  const cx = Math.round(r.left + r.width / 2);
                  const cy = Math.round(r.top + r.height / 2);
                  const hit = document.elementFromPoint(cx, cy);
                  if (!hit || (agreeBtn !== hit && !agreeBtn.contains(hit) && !hit.contains(agreeBtn))) {
                    window.__blastAgreeFirstReadyAt = 0;
                    window.__blastAgreeLastRect = null;
                    return true;
                  }

                  const prev = window.__blastAgreeLastRect;
                  if (!prev || Math.abs(r.left - prev.left) > 2 || Math.abs(r.top - prev.top) > 2) {
                    window.__blastAgreeLastRect = { left: r.left, top: r.top };
                    window.__blastAgreeFirstReadyAt = now;
                    setTimeout(function() {
                      if (window.__blastAutoSignupEnabled) runStep();
                    }, humanDelay(900, 1450));
                    return true;
                  }

                  if (!window.__blastAgreeFirstReadyAt) {
                    window.__blastAgreeFirstReadyAt = now;
                    setTimeout(function() {
                      if (window.__blastAutoSignupEnabled) runStep();
                    }, humanDelay(900, 1450));
                    return true;
                  }

                  if (now - window.__blastAgreeFirstReadyAt < 850) {
                    return true;
                  }

                  activeClickToken++;
                  window.__blastAgreeLastClickedAt = now;
                  window.__blastAgreeFirstReadyAt = 0;
                  window.__blastAgreeLastRect = null;
                  performRealClick(agreeBtn);
                  return true;
                }

                function checkChainOutcomes(fullBodyLower) {
                  const bridge = readAutoBridgeState();
                  if (!bridge.autoEnabled || (!bridge.igEmail && !bridge.igUser)) return false;

                  if (/confirm you['’]?re human|continue you['’]?re human|you['’]?re human|help us confirm|confirm your identity|confirm you['’]?re not a robot|captcha|security check|suspended your account|account has been disabled|we restrict certain activity|protect our community|please wait a few minutes before you try again/i.test(fullBodyLower)) {
                    if (!window.__blastErrorReported && canRunStep('bridge_human_err', 5000)) {
                      window.__blastErrorReported = true;
                      setTimeout(function() {
                        try {
                          if (window.BlastAutoBridge && typeof window.BlastAutoBridge.onHumanVerificationOrError === 'function') {
                            window.BlastAutoBridge.onHumanVerificationOrError('Human verification or restriction detected');
                          }
                        } catch (_) {}
                      }, 1800);
                    }
                    return true;
                  }

                  if (/confirmation code you entered is invalid or has expired|that code isn['’]?t valid/i.test(fullBodyLower)) {
                    if (!window.__blastInvalidOtpFirstSeenAt) {
                      window.__blastInvalidOtpFirstSeenAt = Date.now();
                    } else if ((Date.now() - window.__blastInvalidOtpFirstSeenAt) > 12000 && !window.__blastErrorReported && canRunStep('bridge_otp_err', 5000)) {
                      window.__blastErrorReported = true;
                      try {
                        if (window.BlastAutoBridge && typeof window.BlastAutoBridge.onHumanVerificationOrError === 'function') {
                          window.BlastAutoBridge.onHumanVerificationOrError('Confirmation code rejected by Instagram');
                        }
                      } catch (_) {}
                    }
                    return false;
                  } else {
                    window.__blastInvalidOtpFirstSeenAt = 0;
                  }

                  const path = (location.pathname || '').toLowerCase();
                  const isAuthPath = path.indexOf('/accounts/login') !== -1 ||
                    path.indexOf('/accounts/emailsignup') !== -1 ||
                    path.indexOf('/accounts/signup') !== -1 ||
                    path.indexOf('/challenge') !== -1;

                  const hasNav = !!document.querySelector('nav, svg[aria-label="Home"], a[href="/"], [role="navigation"]');
                  const hasSaveLoginPrompt = fullBodyLower.indexOf('save your login info') !== -1;
                  const isLoggedInPath = path === '/' || path.indexOf('/direct') !== -1 || path.indexOf('/explore') !== -1;

                  if (!isAuthPath && (hasNav || hasSaveLoginPrompt || isLoggedInPath)) {
                    if (canRunStep('bridge_cookie_check', 1800)) {
                      try {
                        if (window.BlastAutoBridge && typeof window.BlastAutoBridge.onSignupCompletedCandidate === 'function') {
                          window.BlastAutoBridge.onSignupCompletedCandidate();
                        }
                      } catch (_) {}
                    }
                    return true;
                  }
                  return false;
                }

                function runStep() {
                  if (!window.__blastAutoSignupEnabled) return;
                  if (location.hostname.toLowerCase().indexOf('instagram.com') === -1) return;

                  const fullBodyLower = normalizeText(document.body ? document.body.innerText : '');
                  if (checkChainOutcomes(fullBodyLower)) return;

                  const pageText = detectActiveScreenText();
                  if (!pageText) return;

                  if (handleAgreeScreen(pageText)) return;
                  if (handleUsernameScreen(pageText)) return;
                  if (handleNameScreen(pageText)) return;
                  if (handleBirthdayScreen(pageText)) return;
                  if (handlePasswordScreen(pageText)) return;
                  if (handleCodeScreen(pageText)) return;
                  if (handleEmailScreen(pageText)) return;
                  handleMobileScreen(pageText);
                }

                window.__blastRunAutoStep = runStep;

                let debounceTimer = null;
                const scheduleRun = function() {
                  if (!window.__blastAutoSignupEnabled) return;
                  if (debounceTimer) clearTimeout(debounceTimer);
                  debounceTimer = setTimeout(runStep, 120);
                };

                function attachObserver() {
                  const target = document.body || document.documentElement;
                  if (target && !window.__blastObserverAttached) {
                    window.__blastObserverAttached = true;
                    const observer = new MutationObserver(scheduleRun);
                    observer.observe(target, { childList: true, subtree: true });
                  }
                }
                attachObserver();
                if (!document.body) {
                  document.addEventListener('DOMContentLoaded', attachObserver);
                }

                setInterval(function() {
                  attachObserver();
                  if (window.__blastAutoSignupEnabled) {
                    runStep();
                  }
                }, 450);

                if (window.__blastAutoSignupEnabled) {
                  runStep();
                }
              } catch (_) {}
            })();
        """.trimIndent()
    }
}
