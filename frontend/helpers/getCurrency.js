import { axios, redux } from 'perun-core'
const { store } = redux

export default async function getCurrency(session) {
  const url = `${window.server}/WsPdna/getCurrentCurrency/${session}`
  try {
    const res = await axios.get(url)
    if (res?.data?.data) {
      store.dispatch({ type: 'GET_THE_CURRENT_CURRENCY', payload: res.data?.data })
    }
  } catch (err) {
    console.error(err)
    store.dispatch({ type: 'FAILED_TO_GET_THE_CURRENT_CURRENCY' })
  }
}
