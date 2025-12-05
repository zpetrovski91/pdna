import actionTypes from './actionTypes.json'

export default function lastCodeValueReducer(state = { lastCodeValue: undefined }, action) {
    switch (action.type) {
        case actionTypes.GOT_LAST_CODE_VALUE:
            return { ...state, lastCodeValue: action.payload }
        case actionTypes.RESET_THE_LAST_CODE_VALUE:
            return { ...state, lastCodeValue: undefined }
        default: return state
    }
}