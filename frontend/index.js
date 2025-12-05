/**
* Import all internal indexes, thus including the code in the final build.
* export all content representing the surface of your plugin API. Noone is expected to call, but wth.
* Wait to be called for render, Core will call you.
*/
import { redux, persistBundleReducers } from 'perun-core'
const { store, injectAsyncReducer } = redux
import Dala from './Dala'
import { EntityWrapper } from './components/Entity'
import { AssetWrapper } from './components/Asset'
import { ClaimWrapper, SingleClaim } from './components/Claim'
import { DisasterTypeWrapper, DisasterDetails } from './components/DisasterType'
import { AdminConsole } from './components/Admin'
import { Reports } from './components/Reports'
// Reducers
import getCodeListReducer from './reducers/getCodeListReducer'
import disasterClaimFormReducer from './reducers/disasterClaimFormReducer'
import additionalDependentDropdownDataReducer from './reducers/additionalDependentDropdownDataReducer'
import dalPerRegionReducer from './reducers/dalPerRegionReducer'
import searchModalReducer from './reducers/searchModalReducer'
import selectedClaimReducer from './reducers/selectedClaimReducer'
import permissionsReducer from './reducers/permissionsReducer'
import currencyReducer from './reducers/currencyReducer'
import coordinatesReducer from './reducers/coordinatesReducer'
import consoleLocationManagement from './reducers/consoleLocationManagementReducer'
import objectTypeIdReducer from './reducers/objectTypeIdReducer'
import assetCategoriesReducer from './reducers/assetCategoriesReducer'
import assetActionsReducer from './reducers/assetActionsReducer'
import assetClaimWithTypesReducer from './reducers/assetClaimWithTypesReducer'
import calculationsReducer from './reducers/calculationsReducer'
import rootLocationReducer from './reducers/rootLocationReducer'
import disasterClaimMainRegistrationReducer from './reducers/disasterClaimMainRegistrationReducer'
import buttonValuationReducer from './reducers/buttonValuationReducer'
import assetObjIdReducer from './reducers/assetObjIdReducer'
import disasterLocationObjIdReducer from './reducers/disasterLocationObjIdReducer'
import lastCodeValueReducer from './reducers/lastCodeValueReducer'
import disasterObjIdReducer from './reducers/disasterObjIdReducer'

injectAsyncReducer(store, 'codes', getCodeListReducer)
injectAsyncReducer(store, 'disasterClaimForm', disasterClaimFormReducer)
injectAsyncReducer(store, 'additionalDependentDropdownData', additionalDependentDropdownDataReducer)
injectAsyncReducer(store, 'dalPerRegion', dalPerRegionReducer)
injectAsyncReducer(store, 'searchModal', searchModalReducer)
injectAsyncReducer(store, 'selectedClaim', selectedClaimReducer)
injectAsyncReducer(store, 'permissions', permissionsReducer)
injectAsyncReducer(store, 'currency', currencyReducer)
injectAsyncReducer(store, 'coordinates', coordinatesReducer)
injectAsyncReducer(store, 'consoleLocationManagement', consoleLocationManagement)
injectAsyncReducer(store, 'objectTypeIdByTableName', objectTypeIdReducer)
injectAsyncReducer(store, 'assetCategories', assetCategoriesReducer)
injectAsyncReducer(store, 'assetActions', assetActionsReducer)
injectAsyncReducer(store, 'assetClaimWithTypes', assetClaimWithTypesReducer)
injectAsyncReducer(store, 'calculations', calculationsReducer)
injectAsyncReducer(store, 'rootLocation', rootLocationReducer)
injectAsyncReducer(store, 'disasterClaimMainRegistration', disasterClaimMainRegistrationReducer)
injectAsyncReducer(store, 'buttonValuation', buttonValuationReducer)
injectAsyncReducer(store, 'assetObjId', assetObjIdReducer)
injectAsyncReducer(store, 'disasterLocation', disasterLocationObjIdReducer)
injectAsyncReducer(store, 'lastCodeValue', lastCodeValueReducer)
injectAsyncReducer(store, 'disasterObjId', disasterObjIdReducer)

const reducersToPersist = ['codes', 'selectedClaim', 'disasterClaimMainRegistration', 'permissions', 'rootLocation', 'currency', 'objectTypeIdByTableName']
persistBundleReducers(reducersToPersist)

const routes = [
  {
    name: 'dala_wrapper',
    path: '/main/dala',
    render: Dala,
    isExact: true
  },
  {
    name: 'entity',
    path: '/main/dala/entity',
    render: EntityWrapper,
    isExact: true
  },
  {
    name: 'claim',
    path: '/main/dala/claim',
    render: ClaimWrapper,
    isExact: true
  },
  {
    name: 'claim_data_container',
    path: '/main/dala/claim/:objectId/:disasterClaimId/:status/:target',
    render: SingleClaim,
    isExact: false
  },
  {
    name: 'asset_type',
    path: '/main/dala/assets',
    render: AssetWrapper,
    isExact: true
  },
  {
    name: 'disaster_type',
    path: '/main/dala/disaster',
    render: DisasterTypeWrapper,
    isExact: true
  },
  {
    name: 'disaster_details',
    path: '/main/dala/disaster/:objectId',
    render: DisasterDetails,
    isExact: true
  },
  {
    name: 'admin_console',
    path: '/main/dala/console',
    render: AdminConsole,
    isExact: true
  },
  {
    name: 'reports',
    path: '/main/dala/reports',
    render: Reports,
    isExact: true
  }
]

export { Dala, routes }
