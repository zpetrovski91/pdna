import { axios, redux } from 'perun-core'
const { store } = redux

export default async function getObjectTypeId (session, tableName, isSecondLevel) {
  const verbPath = `ReactElements/getTypeIdByTableName/${session}/${tableName}`
  const url = `${window.server}/${verbPath}`
  try {
    const res = await axios.get(url)
    if (res.data) {
      if (isSecondLevel) {
        store.dispatch({ type: 'GOT_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL', payload: res.data })
      } else {
        store.dispatch({ type: 'GOT_THE_OBJECT_TYPE_ID_BY_TABLE_NAME', payload: res.data })
      }
    }
  } catch (err) {
    console.error(err)
  }
}
