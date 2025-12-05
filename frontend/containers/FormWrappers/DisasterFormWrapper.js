import { React, PropTypes, connect } from 'perun-core'
import ModalLocationWrapper from './ModalLocationWrapper'

class DisasterFormWrapper extends React.Component {
  constructor(props) {
    super(props)
    this.state = {
      inputId: 'root_LOCATION',
      locationModal: undefined
    }
  }

  componentDidMount() {
    this.displayLocationSelectionModal(this.state.inputId)
  }
  displayLocationSelectionModal = () => {

    this.setState({ locationModal: <ModalLocationWrapper formid={this.props.formid} formInstance={this.props.formInstance} /> })
  }

  render() {
    return <>
      {this.props.children}
      {this.state.locationModal}
    </>
  }
}

DisasterFormWrapper.contextTypes = {
  intl: PropTypes.object.isRequired
}

DisasterFormWrapper.propTypes = {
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
  rootLocation: state.rootLocation.location
})

export default connect(mapStateToProps)(DisasterFormWrapper)
