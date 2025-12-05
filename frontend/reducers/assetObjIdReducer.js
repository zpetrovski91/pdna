import actionTypes from './actionTypes.json'

export default function assetObjIdReducer(state = { assetObjId: undefined }, action) {
    switch (action.type) {
        case actionTypes.GOT_THE_ASSET_OBJECT_ID:
            return { ...state, assetObjId: action.payload }
        case actionTypes.RESET_THE_ASSET_OBJECT_ID:
            return { ...state, assetObjId: undefined }
        default: return state
    }
}