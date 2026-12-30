import { useEffect } from 'react';

export function withLogger(WrappedComponent, label) {
  return function LoggedComponent(props) {
    useEffect(() => {
      console.log(`[withLogger] ${label} mounted with props:`, props);
      return () => console.log(`[withLogger] ${label} unmounted`);
    }, [props]);
    return (
      <div style={{ borderLeft: '4px solid #2563eb', paddingLeft: 12 }}>
        <small style={{ color: '#2563eb', fontWeight: 700 }}>HOC: withLogger({label})</small>
        <WrappedComponent {...props} />
      </div>
    );
  };
}
