import { React, PropTypes, connect, redux } from 'perun-core'
import ModalLocationWrapper from './ModalLocationWrapper'
const { store } = redux
class LocationFromWrapper extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      inputId: 'root_CUSTOM_LOCATION',
      locationModal: undefined
    }
  }

  componentDidMount() {
    const { formInstance, formid } = this.props;
    this.displayLocationSelectionModal(this.state.inputId)
    store.dispatch({ type: 'LOCATION_FORM_INSTANCE', payload: { formInstance, formId: formid } })
  }
  displayLocationSelectionModal = () => {

    this.setState({ locationModal: <ModalLocationWrapper formid={this.props.formid} formInstance={this.props.formInstance} locationInputId='root_CUSTOM_LOCATION' /> })
    store.dispatch({ type: 'RESET_THE_LAST_CODE_VALUE' });
  }

  render() {
    return <>
      {this.props.children}
      {this.state.locationModal}
    </>
  }
}

LocationFromWrapper.contextTypes = {
  intl: PropTypes.object.isRequired
}

LocationFromWrapper.propTypes = {
  session: PropTypes.string,
  formid: PropTypes.string,
  children: PropTypes.node,
  locationObjId: PropTypes.string,
  formInstance: PropTypes.object,
  rootLocation: PropTypes.object
}

const mapStateToProps = state => ({
  session: state.security.svSession,
  locationObjId: state.additionalDependentDropdownData.additionalData,
  rootLocation: state.rootLocation.location,

})

export default connect(mapStateToProps)(LocationFromWrapper)
