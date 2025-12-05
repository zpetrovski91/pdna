import actionTypes from './actionTypes.json'

export default function objectTypeIdReducer(state = { objectTypeId: undefined, objectTypeIdSecondLevel: undefined }, action) {
  switch (action.type) {
    case actionTypes.GOT_THE_OBJECT_TYPE_ID_BY_TABLE_NAME:
      return { ...state, objectTypeId: action.payload }
    case actionTypes.GOT_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL:
      return { ...state, objectTypeIdSecondLevel: action.payload }
    case actionTypes.RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME:
      return { ...state, objectTypeId: undefined }
    case actionTypes.RESET_THE_OBJECT_TYPE_ID_BY_TABLE_NAME_SECOND_LEVEL:
      return { ...state, objectTypeIdSecondLevel: undefined }
    default: return state
  }
}
