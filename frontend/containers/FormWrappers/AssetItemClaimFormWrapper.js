import { React } from 'perun-core'
const { useEffect } = React

export default function AssetItemClaimFormWrapper ({ children }) {
  useEffect(() => {
    const formSections = Array.from(document.getElementsByClassName('form-group field field-object'))
    formSections[3].style.display = 'none'
  }, [])

  return children
}
