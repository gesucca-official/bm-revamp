import React, {useLayoutEffect, useRef, useState} from 'react';
import {createPortal} from 'react-dom';

/**
 * CA-0g G7 (DC35 (1)): the career's line on its login page. main.tsx shows the ordinary login card, unchanged, and this line goes inside
 * it (career.css puts it after the tagline). Loaded with the careers only: until it arrives the page is the ordinary login.
 */
export default function CareerLoginNote() {
  const anchor = useRef<HTMLSpanElement>(null);
  const [card, setCard] = useState<Element | null>(null);
  useLayoutEffect(() => { setCard(anchor.current?.parentElement?.querySelector('form.sheet') ?? null); }, []);
  return <>
    <span ref={anchor} hidden/>
    {card && createPortal(<p className="career-login-note" role="status">Accedi per giocare la carriera.</p>, card)}
  </>;
}
