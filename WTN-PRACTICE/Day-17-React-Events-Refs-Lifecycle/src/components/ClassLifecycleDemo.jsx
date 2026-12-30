import React, { Component } from 'react';

export default class ClassLifecycleDemo extends Component {
  componentDidMount() { console.log('[Class] componentDidMount'); }
  componentDidUpdate(prevProps) {
    if (prevProps.value !== this.props.value) console.log('[Class] componentDidUpdate:', this.props.value);
  }
  componentWillUnmount() { console.log('[Class] componentWillUnmount'); }
  render() {
    return <p>Class Lifecycle Value: <strong>{this.props.value}</strong></p>;
  }
}
