package fr.mnhn.collections.collection_chat.technical.security;

public enum Role {
	SUPER_ADMIN,
	ADMIN,
	DISPATCHER,
	DECIDER,
	PREPARER,
	APPLICANT;

	public static final String[] managerRoles = new String[]{SUPER_ADMIN.name(), ADMIN.name(), DISPATCHER.name(), DECIDER.name(), PREPARER.name()};
}
