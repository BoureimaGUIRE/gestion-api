export function isAdmin(auth) {
  return auth?.roleCode === "ADMIN" || auth?.role === "ADMIN";
}

export function getStatusLabel(item) {
  return item?.actif === false ? "Supprimé" : "Actif";
}
