const root = '#/carriera';
export const careerHubHash = root;
export const careerHash = (id: string) => `${root}/${id}`;
export const careerIdOf = (hash: string): string | undefined =>
  /^#\/carriera\/([a-z0-9]+(?:[-_][a-z0-9]+)*)$/.exec(hash)?.[1];
