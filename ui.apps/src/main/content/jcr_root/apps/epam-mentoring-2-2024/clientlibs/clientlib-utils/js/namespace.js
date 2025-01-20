function createNamespace(namespace) {
  const segments = namespace.split('.');
  let current = window;

  segments.forEach(segment => {
    if (!current[segment]) {
      current[segment] = {};
    }
    current = current[segment];
  });

  return current;
}
