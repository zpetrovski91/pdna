import { axios, redux } from 'perun-core'
const { store } = redux
import { isValidArray } from './utils'

export default async function getCodeList (session, name) {
  store.dispatch({ type: 'GETTING_THE_CODE_LIST' })
  const verbPath = `/ReactElements/getTableWithLike/${session}/SVAROG_CODES/PARENT_CODE_VALUE/${name}/1000`
  const url = `${window.server}${verbPath}`
  try {
    const res = await axios.get(url)
    const codeList = {}
    if (res.data && isValidArray(res.data, 1)) {
      res.data.forEach(code => {
        Reflect.set(codeList, code['SVAROG_CODES.CODE_VALUE'], code['SVAROG_CODES.LABEL_CODE'])
      })
      store.dispatch({ type: 'GOT_THE_CODE_LIST', payload: codeList })
    }
  } catch (err) {
    console.error(err)
    store.dispatch({ type: 'FAILED_TO_GET_THE_CODE_LIST' })
  }
}
