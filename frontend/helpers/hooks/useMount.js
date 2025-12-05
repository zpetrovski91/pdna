import { React } from 'perun-core'
const { useEffect } = React

export default function useMount (...fns) { useEffect(() => { fns.map(fn => fn()) }, []) } //eslint-disable-line
