/** DE-1c: replaced by Vite before bundling; false only when BM_SIGNUP=0 (online build: no registration). */
declare const __BM_SIGNUP__: boolean;

declare module '*?raw' {
  const text: string;
  export default text;
}
